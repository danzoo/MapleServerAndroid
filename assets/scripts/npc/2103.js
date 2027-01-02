var Q_LETTER = 1038;
var LETTER_ITEM = 4031800;

var status = -1;

function start() {
    status = -1;
    action(1, 0, 0);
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
        var qs = cm.getQuestStatus(Q_LETTER);
        if (qs == 0) {
            if (!cm.canHold(LETTER_ITEM, 1)) {
                cm.sendOk("你的道具栏满了，装不下信。腾出一个空位再来找我吧。");
                cm.dispose();
                return;
            }
            cm.sendYesNo("你好呀，旅行者！我要去采蘑菇了，真怕大家为我担心……能帮我把这封信交给彩虹村的#b路卡斯酋长#k吗？");
            return;
        }
        if (qs == 1) {
            cm.sendOk("信已经交给路卡斯酋长了吗？");
            cm.dispose();
            return;
        }
        cm.sendOk("多亏了你，我才能安心采蘑菇。");
        cm.dispose();
    } else if (status == 1) {
        var qs = cm.getQuestStatus(Q_LETTER);
        if (qs == 0) {
            cm.startQuest(Q_LETTER);
            cm.gainItem(LETTER_ITEM, 1);
            cm.sendOk("信就拜托你了，送去彩虹村给路卡斯酋长吧。");
            cm.dispose();
        } else {
            cm.dispose();
        }
    } else {
        cm.dispose();
    }
}
