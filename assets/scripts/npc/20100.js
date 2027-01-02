var QUESTID = 1039;
var MOBS = [[100101, 10], [120100, 10]];
var REWARD_EXP = 100;

var status = -1;

function start() {
    status = -1;
    action(1, 0, 0);
}

function taskDone() {
    for (var i = 0; i < MOBS.length; i++) {
        if (cm.getQuestProgressInt(QUESTID, MOBS[i][0]) < MOBS[i][1]) {
            return false;
        }
    }
    return true;
}

function progressText() {
    return "\r\n蓝蜗牛：" + cm.getQuestProgressInt(QUESTID, 100101) + " / 10"
        + "\r\n蘑菇仔：" + cm.getQuestProgressInt(QUESTID, 120100) + " / 10";
}

function action(mode, type, selection) {
    if (mode == -1) {
        cm.dispose();
        return;
    }
    if (mode == 0 && type != 1) {
        cm.dispose();
        return;
    }
    if (mode == 1) {
        status++;
    } else {
        status--;
    }

    if (status == 0) {
        var qs = cm.getQuestStatus(QUESTID);
        if (qs == 0) {
            cm.sendYesNo("你好，我是#b尤娜#k。我跑出城镇才发现外面全是怪物，想回村子都回不去……你能帮我清理#r10只蓝蜗牛#k和#r10只蘑菇仔#k吗？");
            return;
        }
        if (qs == 1) {
            if (taskDone()) {
                cm.gainExp(REWARD_EXP);
                cm.completeQuest(QUESTID);
                cm.sendOk("怪物少多了，我终于可以放心回家了！太谢谢你了！");
            } else {
                cm.sendOk("还差一些呢。" + progressText());
            }
            cm.dispose();
            return;
        }
        cm.sendOk("谢谢你帮我清理了怪物！");
        cm.dispose();
    } else if (status == 1) {
        var qs = cm.getQuestStatus(QUESTID);
        if (qs == 0) {
            cm.startQuest(QUESTID);
            cm.sendOk("它们就在这附近，拜托你了！");
            cm.dispose();
        } else {
            cm.dispose();
        }
    } else {
        cm.dispose();
    }
}
