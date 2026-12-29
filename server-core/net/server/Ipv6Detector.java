package net.server;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Finds this machine's current global IPv6 address for {@code HOST6}/{@code LANHOST6} values set
 * to {@code auto}; called at startup and periodically while running.
 *
 * <p>The ISP-delegated /64 prefix changes when the DHCPv6 lease renews, so any literal address
 * written into config.yaml goes stale and IPv6 clients get redirected to a dead address. Windows
 * also keeps one or more RFC 4941 temporary (privacy) addresses next to the stable SLAAC address;
 * the stable one is preferred because it survives for the whole lease.
 */
public final class Ipv6Detector {
    private static final Logger log = LoggerFactory.getLogger(Ipv6Detector.class);
    private static final long POWERSHELL_TIMEOUT_SECONDS = 8;

    private Ipv6Detector() {
    }

    /** True when HOST6/LANHOST6 opts into automatic detection instead of naming a fixed address. */
    public static boolean isAuto(String value) {
        return value != null && "auto".equalsIgnoreCase(value.trim());
    }

    /** Returns the preferred global IPv6 literal (compressed, no scope), or null when none exists. */
    public static String detect() {
        if (isWindows()) {
            try {
                String address = detectOnWindows();
                if (address != null) {
                    return address;
                }
                log.warn("Windows IPv6 query returned no usable address; falling back to interface enumeration");
            } catch (Exception e) {
                log.warn("Windows IPv6 detection failed; falling back to interface enumeration", e);
            }
        }
        try {
            return detectFromInterfaces();
        } catch (Exception e) {
            log.warn("IPv6 detection via interface enumeration failed", e);
            return null;
        }
    }

    private static boolean isWindows() {
        String os = System.getProperty("os.name", "");
        return os.toLowerCase().contains("win");
    }

    /**
     * Get-NetIPAddress exposes AddressState and SuffixOrigin, which Java's NetworkInterface API
     * does not: it lets us skip deprecated addresses and put the stable address ahead of the
     * Random (temporary privacy) ones. Output contains only addresses, so there is no code-page
     * or UI-language text to parse.
     */
    private static String detectOnWindows() throws Exception {
        String script = "Get-NetIPAddress -AddressFamily IPv6 -PolicyStore ActiveStore "
                + "| Where-Object { $_.AddressState -eq 'Preferred' -and $_.IPAddress -notmatch '^(::|fe80|ff)' } "
                + "| Sort-Object @{ Expression = { if ($_.SuffixOrigin -eq 'Random') { 1 } else { 0 } } } "
                + "| ForEach-Object { $_.IPAddress }";

        Process process = new ProcessBuilder(powershellExecutable(),
                "-NoProfile", "-NonInteractive", "-Command", script)
                .redirectErrorStream(true)
                .start();
        try {
            if (!process.waitFor(POWERSHELL_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                return null;
            }
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String address = toGlobalIpv6(line);
                    if (address != null) {
                        return address;
                    }
                }
            }
        } finally {
            if (process.isAlive()) {
                process.destroyForcibly();
            }
        }
        return null;
    }

    private static String powershellExecutable() {
        String systemRoot = System.getenv("SystemRoot");
        if (systemRoot != null && !systemRoot.isEmpty()) {
            File exe = new File(systemRoot, "System32\\WindowsPowerShell\\v1.0\\powershell.exe");
            if (exe.isFile()) {
                return exe.getAbsolutePath();
            }
        }
        return "powershell.exe";
    }

    /** Android/Linux/macOS path: first global unicast IPv6 on an up, non-loopback interface. */
    private static String detectFromInterfaces() throws Exception {
        Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
        if (interfaces == null) {
            return null;
        }
        List<String> candidates = new ArrayList<>();
        while (interfaces.hasMoreElements()) {
            NetworkInterface networkInterface = interfaces.nextElement();
            if (!networkInterface.isUp() || networkInterface.isLoopback()) {
                continue;
            }
            Enumeration<InetAddress> addresses = networkInterface.getInetAddresses();
            while (addresses.hasMoreElements()) {
                InetAddress address = addresses.nextElement();
                if (!(address instanceof Inet6Address)) {
                    continue;
                }
                // Global unicast is 2000::/3; this drops link-local fe80::/10, unique-local
                // fc00::/7, loopback and multicast.
                byte[] bytes = address.getAddress();
                if ((bytes[0] & 0xe0) != 0x20) {
                    continue;
                }
                candidates.add(HostPort.wireHost(address));
            }
        }
        return candidates.isEmpty() ? null : candidates.get(0);
    }

    /** Accepts only a global unicast IPv6 literal; anything else returns null. */
    static String toGlobalIpv6(String text) {
        String value = HostPort.normalizeHost(text);
        if (value.isEmpty() || value.indexOf(':') < 0) {
            return null;
        }
        try {
            InetAddress address = InetAddress.getByName(value);
            if (!(address instanceof Inet6Address)) {
                return null;
            }
            byte[] bytes = address.getAddress();
            if ((bytes[0] & 0xe0) != 0x20) {
                return null;
            }
            return HostPort.wireHost(address);
        } catch (UnknownHostException e) {
            return null;
        }
    }
}
