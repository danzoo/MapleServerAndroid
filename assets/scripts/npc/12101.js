var QUESTID = 2188;
var PET_IDS = [5000001, 5000000, 5000004, 5000002, 5000005, 5000034, 5000006, 5000022, 5000653, 5000008];
var PET_FOOD_ID = 2120000;
var PET_FOOD_QTY = 100;
var PET_SOURCE_RYAN = 1;

var status = -1;

function start() {
    status = -1;
    action(1, 0, 0);
}

function foundPetId() {
    var petId = cm.getQuestProgressInt(QUESTID, 1);
    for (var i = 0; i < PET_IDS.length; i++) {
        if (PET_IDS[i] == petId) {
            return petId;
        }
    }
    return 0;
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
            cm.sendYesNo("你好，我是瑞恩。我家养的一只小宠物不小心跑到了#b危险的树林#k里……我真担心它。\r\n\r\n你能帮我去把它找回来吗？");
        } else if (qs == 1) {
            var petId = foundPetId();
            if (cm.getQuestProgressInt(QUESTID, 0) == 1 && petId > 0) {
                cm.sendYesNo("你真的把我的宠物找回来了吗？太感谢你了！\r\n\r\n它好像很喜欢你，这只宠物就送给你吧。\r\n\r\n#i" + petId + "##t" + petId + "#");
            } else {
                cm.sendOk("我的宠物跑进了#b危险的树林#k……找到它以后带回来给我吧！");
                cm.dispose();
            }
        } else {
            cm.sendOk("多亏了你，要好好照顾它哦！");
            cm.dispose();
        }
    } else if (status == 1) {
        var qs = cm.getQuestStatus(QUESTID);
        if (qs == 0) {
            cm.startQuest(QUESTID);
            cm.setQuestProgress(QUESTID, 0, 0);
            cm.setQuestProgress(QUESTID, 1, 0);
            cm.sendOk("太好了！它跑进了#b危险的树林#k。你去找找看吧，找到它之后回来找我。");
            cm.dispose();
        } else if (qs == 1) {
            var petId = foundPetId();
            if (cm.getQuestProgressInt(QUESTID, 0) != 1 || petId == 0) {
                cm.sendOk("还没找到我的宠物吗？它跑进了#b危险的树林#k。");
                cm.dispose();
                return;
            }
            if (!cm.canHold(petId, 1)) {
                cm.sendOk("你的现金背包已经满了，腾出一个空位再来找我吧。");
                cm.dispose();
                return;
            }
            if (!cm.canHold(PET_FOOD_ID, PET_FOOD_QTY)) {
                cm.sendOk("你的消耗栏空间不足，腾出空位再来找我吧。");
                cm.dispose();
                return;
            }
            cm.gainPetItem(petId, PET_SOURCE_RYAN);
            cm.gainItem(PET_FOOD_ID, PET_FOOD_QTY);
            cm.completeQuest(QUESTID);
            cm.sendOk("太感谢你了！这就是我的那只宠物，现在就把它送给你吧。\r\n\r\n另外这些#b宠物食品#k也一起送给你，要好好照顾它哦！");
            cm.dispose();
        } else {
            cm.dispose();
        }
    } else {
        cm.dispose();
    }
}
