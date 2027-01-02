var QUESTID = 2000;
var REQ_LV = 10;
var REQ_ITEMS = [[4000018, 50], [4000003, 30]];
var REWARD_EXP = 300;
var REWARD_COMMON = 1092000;
var REWARD_RARE = 1092001;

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
                cm.sendOk("你这小身板怕是帮不上忙……等升到 #b" + REQ_LV + "级#k 再来找我吧。");
                cm.dispose();
                return;
            }
            cm.sendYesNo("我这房子再不修就要塌了……你愿意帮我找点材料吗？需要 #r50个#i4000018##t4000018##k 和 #b30个#i4000003##t4000003##k。作为报酬，我有一面不错的盾牌可以送给你。");
        } else if (qs == 1) {
            if (haveAll()) {
                cm.sendYesNo("材料都带来了吗？把 #i4000018##t4000018#×50 和 #i4000003##t4000003#×30 交给我吧，这面盾牌就是你的了。");
            } else {
                cm.sendOk("还差一些材料呢。" + progressText() + "\r\n\r\n#b斧木妖#k身上能拿到木块，#b木妖#k身上能拿到树枝。");
                cm.dispose();
            }
        } else {
            cm.sendOk("房子多亏了你才修好，谢谢你！");
            cm.dispose();
        }
    } else if (status == 1) {
        var qs = cm.getQuestStatus(QUESTID);
        if (qs == 0) {
            cm.startQuest(QUESTID);
            cm.sendOk("太好了！木块可以从#b斧木妖#k身上找，树枝可以从#b木妖#k身上找。凑齐之后再来找我吧。");
            cm.dispose();
        } else if (qs == 1) {
            if (!haveAll()) {
                cm.sendOk("材料好像还不够……");
                cm.dispose();
                return;
            }
            var reward = Math.random() < 0.9 ? REWARD_COMMON : REWARD_RARE;
            if (!cm.canHold(reward, 1)) {
                cm.sendOk("你的装备栏已经满了，腾出一个空位再来找我吧。");
                cm.dispose();
                return;
            }
            for (var i = 0; i < REQ_ITEMS.length; i++) {
                cm.gainItem(REQ_ITEMS[i][0], -REQ_ITEMS[i][1]);
            }
            cm.gainItem(reward, 1);
            cm.gainExp(REWARD_EXP);
            cm.completeQuest(QUESTID);
            cm.sendOk("修房子的材料齐了，太感谢你了！这面 #i" + reward + "##t" + reward + "# 送给你，希望用得上。");
            cm.dispose();
        } else {
            cm.dispose();
        }
    } else {
        cm.dispose();
    }
}
