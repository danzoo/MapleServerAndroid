var QUESTID = 1045;
var REQ_QUEST = 1044;
var REQ_ITEM = 4000001;
var REQ_COUNT = 1;
var REQ_MOB = 1210102;
var REQ_MOB_COUNT = 1;
var REWARD_EXP = 700;

var status = -1;

function start() {
    status = -1;
    action(1, 0, 0);
}

function taskDone() {
    return cm.getQuestProgressInt(QUESTID, REQ_MOB) >= REQ_MOB_COUNT
        && cm.haveItem(REQ_ITEM, REQ_COUNT);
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
            if (cm.getQuestStatus(REQ_QUEST) != 2) {
                cm.sendOk("我是#b白瑞德#k，受麦加之托来测试她的学生。先把麦加的全部训练完成再来找我吧。");
                cm.dispose();
                return;
            }
            cm.sendYesNo("我是#b白瑞德#k，麦加拜托我测试你的实力。去打倒彩虹岛上最强的怪物#r花蘑菇#k，带回#b1个花蘑菇盖#k 吧。");
            return;
        }
        if (qs == 1) {
            if (taskDone()) {
                cm.sendYesNo("花蘑菇打倒了吗？把花蘑菇盖交给我吧。");
            } else {
                cm.sendOk("还没达成要求呢。\r\n花蘑菇：" + cm.getQuestProgressInt(QUESTID, REQ_MOB) + " / 1 只"
                    + "\r\n#i" + REQ_ITEM + "##t" + REQ_ITEM + "#：" + cm.itemQuantity(REQ_ITEM) + " / 1");
                cm.dispose();
            }
            return;
        }
        cm.sendOk("你已经通过了测试，去更大的世界看看吧！");
        cm.dispose();
    } else if (status == 1) {
        var qs = cm.getQuestStatus(QUESTID);
        if (qs == 0) {
            cm.startQuest(QUESTID);
            cm.sendOk("#b花蘑菇#k就在彩虹岛一带出没，小心它们的冲撞。");
            cm.dispose();
        } else if (qs == 1) {
            if (!taskDone()) {
                cm.sendOk("要求好像还没达成……");
                cm.dispose();
                return;
            }
            cm.gainItem(REQ_ITEM, -REQ_COUNT);
            cm.gainExp(REWARD_EXP);
            cm.completeQuest(QUESTID);
            cm.sendOk("不错，动作很利落。麦加的训练到此全部结束了，你已经可以去金银岛闯荡了！");
            cm.dispose();
        } else {
            cm.dispose();
        }
    } else {
        cm.dispose();
    }
}
