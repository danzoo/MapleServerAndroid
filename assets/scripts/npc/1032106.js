var QUESTID = 2089;
var REQ_LV = 10;
var REQ_ITEMS = [[4000003, 30], [4000004, 30], [4000010, 10]];
var REWARD_EXP = 250;
var REWARD_ITEMS = [[2000003, 25]];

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
                cm.sendOk("哼，连 #b" + REQ_LV + "级#k 都没有的人类，可帮不上我的忙。");
                cm.dispose();
                return;
            }
            cm.sendYesNo("哼，人类。我正为家庭作业发愁呢……你要是能帮我找来 #r30根#i4000003##t4000003##k、#b30个#i4000004##t4000004##k 和 #b10个#i4000010##t4000010##k，我就领你这份情。");
        } else if (qs == 1) {
            if (haveAll()) {
                cm.sendYesNo("药水的材料都带来了吗？把 #i4000003##t4000003#×30、#i4000004##t4000004#×30 和 #i4000010##t4000010#×10 交给我吧。");
            } else {
                cm.sendOk("不够不够。" + progressText() + "\r\n\r\n树枝去砍#b木妖#k，绿液球和绿水灵珠去找#b绿水灵#k。");
                cm.dispose();
            }
        } else {
            cm.sendOk("作业总算交上去了……哼，算你有点用。");
            cm.dispose();
        }
    } else if (status == 1) {
        var qs = cm.getQuestStatus(QUESTID);
        if (qs == 0) {
            cm.startQuest(QUESTID);
            cm.sendOk("那就说定了。树枝去砍#b木妖#k，绿液球和绿水灵珠去找#b绿水灵#k。凑齐了再来找我。");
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
            cm.sendOk("哼哼，勉强合格。这些 #i2000003##t2000003# 拿去，算是辛苦费吧。");
            cm.dispose();
        } else {
            cm.dispose();
        }
    } else {
        cm.dispose();
    }
}
