var Q_CHIEF = 1040;
var CHAIN = [1041, 1042, 1043, 1044];

var TASK = {
    1041: { mob: 130100, mobName: "木妖", mobNeed: 5, item: 4000003, itemNeed: 3, exp: 150,
            startItem: 1332066, startItemCount: 1, rewards: [] },
    1042: { mob: 130101, mobName: "红蜗牛", mobNeed: 5, item: 0, itemNeed: 0, exp: 175,
            startItem: 0, startItemCount: 0, rewards: [[2010002, 10], [2010003, 10]] },
    1043: { mob: 210100, mobName: "绿水灵", mobNeed: 3, item: 4000004, itemNeed: 1, exp: 200,
            startItem: 0, startItemCount: 0, rewards: [] },
    1044: { mob: 9500102, mobName: "花蘑菇", mobNeed: 2, item: 0, itemNeed: 0, exp: 250,
            startItem: 0, startItemCount: 0, rewards: [[2010001, 15], [2010004, 15]] }
};

var OFFER = {
    1041: "我是#b麦加#k，在这里独自训练。你是路卡斯酋长介绍来的吧？先从弱小的怪物练起——打倒#r5只木妖#k，再带#b3根树枝#k回来给我。",
    1042: "你从木妖那里回来了？不错，看来你有点天赋。这次加大强度，去打倒#r5只红蜗牛#k。它们比木妖快，小心点。",
    1043: "红蜗牛都搞定了？接下来挑战更强的怪物——打倒#r3只绿水灵#k，并带回#b1个绿液球#k。",
    1044: "绿液球拿到了？很好，这次去挑战真正强大的怪物——打倒#r2只花蘑菇#k。"
};

var STARTED = {
    1041: "这把#b新手刮胡刀#k先给你用。按#bCtrl#k键普通攻击打倒#r5只木妖#k，带#b3根树枝#k回来。",
    1042: "#b红蜗牛#k在彩虹岛各处都能找到，打倒#r5只#k再来找我。",
    1043: "#b绿水灵#k在蘑菇丛深处一带，打倒#r3只#k并带回#b1个绿液球#k。",
    1044: "#b花蘑菇#k在修炼场里，从旁边的传送门进去，打倒#r2只#k再来找我。"
};

var REMIND = {
    1041: "去打倒#r5只木妖#k并带#b3根树枝#k回来。",
    1042: "去打倒#r5只红蜗牛#k。",
    1043: "去打倒#r3只绿水灵#k并带回#b1个绿液球#k。",
    1044: "去打倒#r2只花蘑菇#k。"
};

var TURNIN = {
    1041: "树枝和木妖的狩猎都完成了吗？交给我看看吧。",
    1042: "红蜗牛都打倒了？",
    1043: "绿水灵和绿液球都带来了吗？",
    1044: "花蘑菇都解决了吗？"
};

var DONE = {
    1041: "不错，树枝正好3根。休息一下，想继续训练就再来找我。",
    1042: "干得好！这些补给品你拿着，当作辛苦费吧。",
    1043: "绿液球拿到了，很好。休息一下再来找我吧。",
    1044: "连花蘑菇都能打倒了，你进步很快！"
};

var status = -1;
var current = 0;

function start() {
    status = -1;
    current = 0;
    action(1, 0, 0);
}

function mobDone(qid) {
    var t = TASK[qid];
    return cm.getQuestProgressInt(qid, t.mob) >= t.mobNeed;
}

function itemDone(qid) {
    var t = TASK[qid];
    return t.item == 0 || cm.haveItem(t.item, t.itemNeed);
}

function taskDone(qid) {
    return mobDone(qid) && itemDone(qid);
}

function progressText(qid) {
    var t = TASK[qid];
    var text = "\r\n" + t.mobName + "：" + cm.getQuestProgressInt(qid, t.mob) + " / " + t.mobNeed + " 只";
    if (t.item > 0) {
        text += "\r\n#i" + t.item + "##t" + t.item + "#：" + cm.itemQuantity(t.item) + " / " + t.itemNeed;
    }
    return text;
}

function firstPending() {
    for (var i = 0; i < CHAIN.length; i++) {
        if (cm.getQuestStatus(CHAIN[i]) != 2) {
            return CHAIN[i];
        }
    }
    return 0;
}

function canStart(qid) {
    if (qid == CHAIN[0]) {
        return cm.getQuestStatus(Q_CHIEF) == 1;
    }
    for (var i = 1; i < CHAIN.length; i++) {
        if (CHAIN[i] == qid) {
            return cm.getQuestStatus(CHAIN[i - 1]) == 2;
        }
    }
    return false;
}

function completeTask(qid) {
    var t = TASK[qid];
    for (var i = 0; i < t.rewards.length; i++) {
        if (!cm.canHold(t.rewards[i][0], t.rewards[i][1])) {
            cm.sendOk("你的道具栏已经满了，腾出一个空位再来找我吧。");
            cm.dispose();
            return;
        }
    }
    if (t.item > 0) {
        cm.gainItem(t.item, -t.itemNeed);
    }
    for (var i = 0; i < t.rewards.length; i++) {
        cm.gainItem(t.rewards[i][0], t.rewards[i][1]);
    }
    cm.gainExp(t.exp);
    cm.completeQuest(qid);
    cm.sendOk(DONE[qid]);
    cm.dispose();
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
        if (cm.getQuestStatus(Q_CHIEF) == 0) {
            cm.sendOk("你是酋长介绍来的吗？先去彩虹村找路卡斯酋长聊聊吧。");
            cm.dispose();
            return;
        }
        current = firstPending();
        if (current == 0) {
            cm.sendOk("你已经完成了所有训练。去更大的世界闯闯吧！");
            cm.dispose();
            return;
        }
        if (cm.getQuestStatus(current) == 0) {
            if (!canStart(current)) {
                cm.sendOk("先把前面的训练完成再来找我吧。");
                cm.dispose();
                return;
            }
            var t = TASK[current];
            if (t.startItem > 0 && !cm.canHold(t.startItem, t.startItemCount)) {
                cm.sendOk("你的装备栏已经满了，腾出一个空位再来找我吧。");
                cm.dispose();
                return;
            }
            cm.sendYesNo(OFFER[current]);
            return;
        }
        if (taskDone(current)) {
            cm.sendYesNo(TURNIN[current]);
        } else {
            cm.sendOk(REMIND[current] + progressText(current));
            cm.dispose();
        }
    } else if (status == 1) {
        if (current == 0) {
            cm.dispose();
            return;
        }
        if (cm.getQuestStatus(current) == 0) {
            var t = TASK[current];
            cm.startQuest(current);
            if (t.startItem > 0) {
                cm.gainItem(t.startItem, t.startItemCount);
            }
            cm.sendOk(STARTED[current]);
            cm.dispose();
        } else if (cm.getQuestStatus(current) == 1) {
            if (!taskDone(current)) {
                cm.sendOk("要求好像还没达成……");
                cm.dispose();
                return;
            }
            completeTask(current);
        } else {
            cm.dispose();
        }
    } else {
        cm.dispose();
    }
}
