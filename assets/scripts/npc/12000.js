var Q_LETTER = 1038;
var Q_CHIEF = 1040;
var LETTER_ITEM = 4031800;
var LETTER_REWARD = [[2000000, 5], [2000003, 5]];
var RECOMMEND_ITEM = 4031801;

var status = -1;

function start() {
    status = -1;
    action(1, 0, 0);
}

function trainDone(qid) {
    return cm.getQuestStatus(qid) == 2;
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
        var q1038 = cm.getQuestStatus(Q_LETTER);
        if (q1038 == 1) {
            if (!cm.haveItem(LETTER_ITEM, 1)) {
                cm.sendOk("嗯？你说玛丽亚托你带了信？可我什么也没看到啊。");
                cm.dispose();
                return;
            }
            for (var i = 0; i < LETTER_REWARD.length; i++) {
                if (!cm.canHold(LETTER_REWARD[i][0], LETTER_REWARD[i][1])) {
                    cm.sendOk("你的道具栏已经满了，腾出一个空位再来找我吧。");
                    cm.dispose();
                    return;
                }
            }
            cm.gainItem(LETTER_ITEM, -1);
            for (var i = 0; i < LETTER_REWARD.length; i++) {
                cm.gainItem(LETTER_REWARD[i][0], LETTER_REWARD[i][1]);
            }
            cm.gainExp(40);
            cm.completeQuest(Q_LETTER);
            cm.sendOk("玛丽亚没事就好，我也就放心了。对了，我想介绍一位能训练你的人给你认识，她就在东边的训练场，叫#b麦加#k。");
            cm.dispose();
            return;
        }
        var q1040 = cm.getQuestStatus(Q_CHIEF);
        if (q1038 == 2 && q1040 == 0) {
            cm.sendYesNo("东边训练场有位叫#b麦加#k的冒险家，她可以训练你变得更强。去接受她的全部训练，完成之后再回来找我吧。");
            return;
        }
        if (q1040 == 1) {
            var d1 = trainDone(1041);
            var d2 = trainDone(1042);
            var d3 = trainDone(1043);
            var d4 = trainDone(1044);
            if (!(d1 && d2 && d3 && d4)) {
                cm.sendOk("麦加的训练还没全部完成呢。\r\n第一次训练：" + (d1 ? "已完成" : "未完成")
                    + "\r\n第二次训练：" + (d2 ? "已完成" : "未完成")
                    + "\r\n第三次训练：" + (d3 ? "已完成" : "未完成")
                    + "\r\n最后训练：" + (d4 ? "已完成" : "未完成"));
                cm.dispose();
                return;
            }
            if (!cm.canHold(RECOMMEND_ITEM, 1)) {
                cm.sendOk("你的道具栏满了，装不下推荐书。腾出一个空位再来找我吧。");
                cm.dispose();
                return;
            }
            cm.completeQuest(Q_CHIEF);
            cm.gainItem(RECOMMEND_ITEM, 1);
            cm.gainExp(500);
            cm.sendOk("你完成了麦加的全部训练，真了不起！这封#b推荐书#k你拿着，希望对你的冒险有帮助。");
            cm.dispose();
            return;
        }
        if (q1040 == 2) {
            cm.sendOk("你已经能独当一面了，去更大的世界闯荡吧！");
            cm.dispose();
            return;
        }
        cm.sendOk("欢迎来到彩虹村！");
        cm.dispose();
    } else if (status == 1) {
        var q1038 = cm.getQuestStatus(Q_LETTER);
        var q1040 = cm.getQuestStatus(Q_CHIEF);
        if (q1038 == 2 && q1040 == 0) {
            cm.startQuest(Q_CHIEF);
            cm.sendOk("训练场就在彩虹村东边，去找麦加吧！");
            cm.dispose();
        } else {
            cm.dispose();
        }
    } else {
        cm.dispose();
    }
}
