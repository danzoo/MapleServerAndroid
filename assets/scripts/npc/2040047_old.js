/**
 * @author: Eric
 * @npc: Sgt. Anderson
 * @maps: Ludibrium PQ Maps
 * @func: Ludi PQ (Warps you out)
 */

var status = -1;

function start() {
    if (cm.getMapId() != 922010000 && cm.getMapId() != 922010800) {
        cm.sendYesNo("离开这一关后，如果你想再挑战这个任务，就得从头开始了。你确定要离开这张地图吗？");
    } else if (cm.getMapId() == 922010800) {
        cm.sendSimple("需要帮忙吗？#b\r\n#L0#我需要平台玩偶。#l\r\n#L1#我想离开这里。#l#k");
    } else {
        cm.removeAll(4001022); // pass of dimension
        cm.removeAll(4001023);
        cm.removeAll(4001454); // platform puppet
        cm.warp(221024500, 0);
        cm.dispose();
    }
}

function action(mode, type, selection) {
    if (mode == 1) {
        status++;
    } else if (mode == 0 && (status == 0 || status == -1)) {
        cm.sendNext("我明白了。集合队员的力量，再加把劲吧！");
        cm.dispose();
        return;
    } else {
        status--;
    }
    if (status == 0) {
        if (cm.getMapId() == 922010800) {
            if (selection == 0) {
                cm.sendNext("你得到了平台玩偶。把它放在平台上，就会产生和有人站在那里一样的效果。\r\n不过要记住，这个道具只能在这里使用。");
                cm.gainItem(4001454, 1);
                cm.dispose();
            } else {
                cm.sendYesNo("离开这一关后，如果你想再挑战这个任务，就得从头开始了。你确定要离开这张地图吗？");
            }
        } else {
            var eim = cm.getPlayer().getEventInstance();
            if (eim != null) {
                eim.removePlayer(cm.getPlayer());
            } else {
                cm.warp(922010000, 0);
            }
            cm.dispose();
        }
    } else if (status == 1) {
        var eim = cm.getPlayer().getEventInstance();
        if (eim != null) {
            eim.removePlayer(cm.getPlayer());
        } else {
            cm.warp(922010000, 0);
        }
        cm.dispose();
    }
}