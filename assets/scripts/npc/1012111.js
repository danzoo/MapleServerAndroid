var QUESTID = 2088;
var REQ_LV = 10;
var REQ_ITEMS = [[4000001, 40], [4000011, 10]];
var REWARD_EXP = 300;
var REWARD_ITEMS = [[2000000, 25]];

var status = -1;

function start() {
    status = -1;
    action(1, 0, 0);
}

function haveAll() {
    for (var i = 0; i < REQ_ITEMS.length; i++) {
        if (!cm.haveItem(REQ_ITEMS[i][0], REQ_ITEMS[i][1])) {
            return false;
        }
    }
    return true;
}

function progressText() {
    var text = "";
    for (var i = 0; i < REQ_ITEMS.length; i++) {
        var id = REQ_ITEMS[i][0];
        text += "\r\n#i" + id + "##t" + id + "#：" + cm.itemQuantity(id) + " / " + REQ_ITEMS[i][1];
    }
    return text;
}

function canHoldRewards() {
    for (var i = 0; i < REWARD_ITEMS.length; i++) {
        if (!cm.canHold(REWARD_ITEMS[i][0], REWARD_ITEMS[i][1])) {
            return false;
        }
    }
    return true;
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
            if (cm.getPlayer().getLevel() < REQ_LV) {
                cm.sendOk("研究蘑菇怪物需要安静，等升到 #b" + REQ_LV + "级#k 再来找我帮忙吧。");
                cm.dispose();
                return;
            }
            cm.sendYesNo("你好，我是#b布鲁斯#k，正在射手村研究各种怪物和动物。你愿意帮我收集一些研究材料吗？需要 #r40个#i4000001##t4000001##k 和 #b10个#i4000011##t4000011##k。");
        } else if (qs == 1) {
            if (haveAll()) {
                cm.sendYesNo("研究材料带来了吗？把 #i4000001##t4000001#×40 和 #i4000011##t4000011#×10 交给我吧。");
            } else {
                cm.sendOk("还差一些材料呢。" + progressText() + "\r\n\r\n#b花蘑菇#k身上能打到花蘑菇盖，#b蘑菇仔#k身上能打到蘑菇芽孢。");
                cm.dispose();
            }
        } else {
            cm.sendOk("多亏了你，我的研究又能继续下去了。");
            cm.dispose();
        }
    } else if (status == 1) {
        var qs = cm.getQuestStatus(QUESTID);
        if (qs == 0) {
            cm.startQuest(QUESTID);
            cm.sendOk("谢谢你！#b花蘑菇#k身上能打到花蘑菇盖，#b蘑菇仔#k身上能打到蘑菇芽孢。凑齐之后再来找我吧。");
            cm.dispose();
        } else if (qs == 1) {
            if (!haveAll()) {
                cm.sendOk("材料好像还不够……");
                cm.dispose();
                return;
            }
            if (!canHoldRewards()) {
                cm.sendOk("你的道具栏已经满了，腾出一个空位再来找我吧。");
                cm.dispose();
                return;
            }
            for (var i = 0; i < REQ_ITEMS.length; i++) {
                cm.gainItem(REQ_ITEMS[i][0], -REQ_ITEMS[i][1]);
            }
            for (var i = 0; i < REWARD_ITEMS.length; i++) {
                cm.gainItem(REWARD_ITEMS[i][0], REWARD_ITEMS[i][1]);
            }
            cm.gainExp(REWARD_EXP);
            cm.completeQuest(QUESTID);
            cm.sendOk("研究材料都齐了，太感谢你了！这些 #i2000000##t2000000# 请你收下。");
            cm.dispose();
        } else {
            cm.dispose();
        }
    } else {
        cm.dispose();
    }
}
