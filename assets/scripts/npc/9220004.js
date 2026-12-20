/**
 Happy - Happy ville
 @author Ronan
 **/
var status = -1;

function start() {
    action(1, 0, 0);
}

function action(mode, type, selection) {
    if (mode == -1) {
        cm.dispose();
    } else {
        if (status == 0 && mode == 0) {
            cm.sendOk("想找我的时候再来和我说话吧。");
            cm.dispose();
        }
        if (mode == 1) {
            status++;
        } else {
            status--;
        }

        if (status == 0) {
            cm.sendSimple("#b<组队任务：幸福村>#k\r\n所谓突袭，就是许多人一起挑战极其强大的怪物。这里也一样，任何人都能参与讨伐出现的怪物。你想做什么？\r\n#b\r\n#L0#召唤小雪人。\r\n#L1#召唤迷路的鲁道夫。\r\n#L2#没什么，只是随便逛逛。#k");
        } else if (status == 1) {
            if (selection == 0) {
                if (cm.getMap().getMonsters().size() > 1) {  //reactor as a monster? wtf
                    cm.sendOk("清空该区域的所有怪物，就能召唤小雪人。");
                    cm.dispose();
                    return;
                }

                cm.getMap().spawnMonsterOnGroundBelow(9500317, 1700, 80);
            } else if (selection == 1) {
                if (cm.getMap().getMonsters().size() > 6) {  //reactor as a monster? wtf
                    cm.sendOk("这里现在太拥挤了。先清理一些怪物再试吧。");
                    cm.dispose();
                    return;
                }

                cm.getMap().spawnMonsterOnGroundBelow(9500320, 1700, 80);
            } else {
                cm.sendOk("那好吧。");
            }

            cm.dispose();
        }
    }
} 