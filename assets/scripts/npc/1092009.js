var QUESTID = 2176;
var REQ_LV = 15;
var REQ_ITEMS = [[4000002, 50]];
var REWARD_EXP = 1300;
var REWARD_ITEMS = [];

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
                cm.sendOk("打扫这艘大船可是个体力活……等你升到 #b" + REQ_LV + "级#k 再来帮我吧。");
                cm.dispose();
                return;
            }
            cm.sendYesNo("你好，我是负责打扫这艘诺特勒斯号的#b里德#k。擦船用的抹布都已经破得不成样子了……你能帮我找 #r50个#i4000002##t4000002##k 来当新抹布吗？");
        } else if (qs == 1) {
            if (haveAll()) {
                cm.sendYesNo("找到抹布了吗？把 #i4000002##t4000002#×50 交给我吧。");
            } else {
                cm.sendOk("还差一些呢。" + progressText() + "\r\n\r\n#b漂漂猪#k身上系着的蝴蝶结正好可以做抹布。");
                cm.dispose();
            }
        } else {
            cm.sendOk("这下又有新抹布用了，真是太感谢你了！");
            cm.dispose();
        }
    } else if (status == 1) {
        var qs = cm.getQuestStatus(QUESTID);
        if (qs == 0) {
            cm.startQuest(QUESTID);
            cm.sendOk("太谢谢你了！#b漂漂猪#k身上系着的蝴蝶结正好合适，凑齐 50 个再来找我吧。");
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
            cm.sendOk("这下又有新抹布用了，真是太感谢你了！");
            cm.dispose();
        } else {
            cm.dispose();
        }
    } else {
        cm.dispose();
    }
}
