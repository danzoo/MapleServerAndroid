package client.processor.stat;

import client.Job;
import org.junit.jupiter.api.Test;

import java.util.function.BiFunction;

import static org.junit.jupiter.api.Assertions.*;

class AssignAPProcessorTest {

    @Test
    void getMinHp() {
        int max_level = 200;

        BiFunction<Job,Integer,Integer> f = AssignAPProcessor::getMinHp;

        assertAll(
                // Beginners
                () -> assertEquals(2438, f.apply(Job.BEGINNER, max_level)),

                // Warrior (Explorer)
                () -> assertEquals(4918, f.apply(Job.WARRIOR, max_level)),

                () -> assertEquals(5218, f.apply(Job.FIGHTER, max_level)),
                () -> assertEquals(5218, f.apply(Job.CRUSADER, max_level)),
                () -> assertEquals(5218, f.apply(Job.HERO, max_level)),

                () -> assertEquals(4918, f.apply(Job.PAGE, max_level)),
                () -> assertEquals(4918, f.apply(Job.WHITEKNIGHT, max_level)),
                () -> assertEquals(4918, f.apply(Job.PALADIN, max_level)),

                () -> assertEquals(4918, f.apply(Job.SPEARMAN, max_level)),
                () -> assertEquals(4918, f.apply(Job.DRAGONKNIGHT, max_level)),
                () -> assertEquals(4918, f.apply(Job.DARKKNIGHT, max_level)),

                // Magician (Explorer)
                () -> assertEquals(2054, f.apply(Job.MAGICIAN, max_level)),

                () -> assertEquals(2054, f.apply(Job.FP_WIZARD, max_level)),
                () -> assertEquals(2054, f.apply(Job.FP_MAGE, max_level)),
                () -> assertEquals(2054, f.apply(Job.FP_ARCHMAGE, max_level)),

                () -> assertEquals(2054, f.apply(Job.IL_WIZARD, max_level)),
                () -> assertEquals(2054, f.apply(Job.IL_MAGE, max_level)),
                () -> assertEquals(2054, f.apply(Job.IL_ARCHMAGE, max_level)),

                () -> assertEquals(2054, f.apply(Job.CLERIC, max_level)),
                () -> assertEquals(2054, f.apply(Job.PRIEST, max_level)),
                () -> assertEquals(2054, f.apply(Job.BISHOP, max_level)),

                // Bowman (Explorer)
                () -> assertEquals(4058, f.apply(Job.BOWMAN, max_level)),

                () -> assertEquals(4358, f.apply(Job.HUNTER, max_level)),
                () -> assertEquals(4358, f.apply(Job.RANGER, max_level)),
                () -> assertEquals(4358, f.apply(Job.BOWMASTER, max_level)),

                () -> assertEquals(4358, f.apply(Job.CROSSBOWMAN, max_level)),
                () -> assertEquals(4358, f.apply(Job.SNIPER, max_level)),
                () -> assertEquals(4358, f.apply(Job.MARKSMAN, max_level)),

                // Thief (Explorer)
                () -> assertEquals(4058, f.apply(Job.THIEF, max_level)),

                () -> assertEquals(4358, f.apply(Job.ASSASSIN, max_level)),
                () -> assertEquals(4358, f.apply(Job.HERMIT, max_level)),
                () -> assertEquals(4358, f.apply(Job.NIGHTLORD, max_level)),

                () -> assertEquals(4358, f.apply(Job.BANDIT, max_level)),
                () -> assertEquals(4358, f.apply(Job.CHIEFBANDIT, max_level)),
                () -> assertEquals(4358, f.apply(Job.SHADOWER, max_level)),

                // Pirate (Explorer)
                () -> assertEquals(4438, f.apply(Job.PIRATE, max_level)),

                () -> assertEquals(4738, f.apply(Job.BRAWLER, max_level)),
                () -> assertEquals(4738, f.apply(Job.MARAUDER, max_level)),
                () -> assertEquals(4738, f.apply(Job.BUCCANEER, max_level)),

                () -> assertEquals(4738, f.apply(Job.GUNSLINGER, max_level)),
                () -> assertEquals(4738, f.apply(Job.OUTLAW, max_level)),
                () -> assertEquals(4738, f.apply(Job.CORSAIR, max_level))
        );
    }

    @Test
    void getMinMp() {
        int max_level = 200;

        BiFunction<Job,Integer,Integer> f = AssignAPProcessor::getMinMp;

        assertAll(
                // Beginners
                () -> assertEquals(1995, f.apply(Job.BEGINNER, max_level)),

                // Warrior (Explorer)
                () -> assertEquals(855, f.apply(Job.WARRIOR, max_level)),

                () -> assertEquals(855, f.apply(Job.FIGHTER, max_level)),
                () -> assertEquals(855, f.apply(Job.CRUSADER, max_level)),
                () -> assertEquals(855, f.apply(Job.HERO, max_level)),

                () -> assertEquals(955, f.apply(Job.PAGE, max_level)),
                () -> assertEquals(955, f.apply(Job.WHITEKNIGHT, max_level)),
                () -> assertEquals(955, f.apply(Job.PALADIN, max_level)),

                () -> assertEquals(955, f.apply(Job.SPEARMAN, max_level)),
                () -> assertEquals(955, f.apply(Job.DRAGONKNIGHT, max_level)),
                () -> assertEquals(955, f.apply(Job.DARKKNIGHT, max_level)),

                // Magician (Explorer)
                () -> assertEquals(4399, f.apply(Job.MAGICIAN, max_level)),

                () -> assertEquals(4849, f.apply(Job.FP_WIZARD, max_level)),
                () -> assertEquals(4849, f.apply(Job.FP_MAGE, max_level)),
                () -> assertEquals(4849, f.apply(Job.FP_ARCHMAGE, max_level)),

                () -> assertEquals(4849, f.apply(Job.IL_WIZARD, max_level)),
                () -> assertEquals(4849, f.apply(Job.IL_MAGE, max_level)),
                () -> assertEquals(4849, f.apply(Job.IL_ARCHMAGE, max_level)),

                () -> assertEquals(4849, f.apply(Job.CLERIC, max_level)),
                () -> assertEquals(4849, f.apply(Job.PRIEST, max_level)),
                () -> assertEquals(4849, f.apply(Job.BISHOP, max_level)),

                // Bowman (Explorer)
                () -> assertEquals(2785, f.apply(Job.BOWMAN, max_level)),

                () -> assertEquals(2935, f.apply(Job.HUNTER, max_level)),
                () -> assertEquals(2935, f.apply(Job.RANGER, max_level)),
                () -> assertEquals(2935, f.apply(Job.BOWMASTER, max_level)),

                () -> assertEquals(2935, f.apply(Job.CROSSBOWMAN, max_level)),
                () -> assertEquals(2935, f.apply(Job.SNIPER, max_level)),
                () -> assertEquals(2935, f.apply(Job.MARKSMAN, max_level)),

                // Thief (Explorer)
                () -> assertEquals(2785, f.apply(Job.THIEF, max_level)),

                () -> assertEquals(2935, f.apply(Job.ASSASSIN, max_level)),
                () -> assertEquals(2935, f.apply(Job.HERMIT, max_level)),
                () -> assertEquals(2935, f.apply(Job.NIGHTLORD, max_level)),

                () -> assertEquals(2935, f.apply(Job.BANDIT, max_level)),
                () -> assertEquals(2935, f.apply(Job.CHIEFBANDIT, max_level)),
                () -> assertEquals(2935, f.apply(Job.SHADOWER, max_level)),

                // Pirate (Explorer)
                () -> assertEquals(3545, f.apply(Job.PIRATE, max_level)),

                () -> assertEquals(3695, f.apply(Job.BRAWLER, max_level)),
                () -> assertEquals(3695, f.apply(Job.MARAUDER, max_level)),
                () -> assertEquals(3695, f.apply(Job.BUCCANEER, max_level)),

                () -> assertEquals(3695, f.apply(Job.GUNSLINGER, max_level)),
                () -> assertEquals(3695, f.apply(Job.OUTLAW, max_level)),
                () -> assertEquals(3695, f.apply(Job.CORSAIR, max_level))
        );
    }
}
