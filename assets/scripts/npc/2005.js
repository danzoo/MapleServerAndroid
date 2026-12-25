var QUESTID = 2098;
var REQ_ITEM = 4000019;
var REQ_COUNT = 10;
var REWARD_ITEM = 2002031;
var REWARD_COUNT = 50;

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
        var qs = cm.getQuestStatus(QUESTID);
        if (qs == 0) {
            cm.sendYesNo("你好，我是叁，正好有件事想拜托你，帮我搜集几个#b绿色蜗牛壳#k好吗？作为报酬我会给你一些我家秘制的#b吸金药水#k哦。\r\n#c【需要】#k：\r\n#i4000019##t4000019# × 10\r\n#g【报酬】#k：\r\n#i2002031##t2002031# × 50");
        } else if (qs == 1) {
            var have = cm.itemQuantity(REQ_ITEM);
            if (have >= REQ_COUNT) {
                cm.sendYesNo("你带来了我需要的东西吗？现在交付吗？\r\n需要：#i4000019##t4000019# × 10\r\n报酬：#i2002031##t2002031# × 50");
            } else {
                cm.sendOk("还差一些呢。你现在收集了 #b" + have + "#k 个#i4000019##t4000019#，需要 #r10个#k。绿色蜗牛身上就能找到。");
                cm.dispose();
            }
        } else {
            cm.sendOk("多亏了你，我的事已经解决了。祝你在冒险岛旅途愉快！");
            cm.dispose();
        }
    } else if (status == 1) {
        var qs = cm.getQuestStatus(QUESTID);
        if (qs == 0) {
            cm.startQuest(QUESTID);
            cm.sendOk("太好了！绿色蜗牛身上就能找到#i4000019##t4000019#。收集满 #b10个#k 之后再来找我吧。");
            cm.dispose();
        } else if (qs == 1) {
            if (cm.haveItem(REQ_ITEM, REQ_COUNT)) {
                if (!cm.canHold(REWARD_ITEM, REWARD_COUNT)) {
                    cm.sendOk("你的道具栏已经满了，装不下奖励。腾出一个空位之后再交给我吧。");
                    cm.dispose();
                    return;
                }
                cm.gainItem(REQ_ITEM, -REQ_COUNT);
                cm.gainItem(REWARD_ITEM, REWARD_COUNT);
                cm.completeQuest(QUESTID);
                cm.sendOk("这是约定的 #r50瓶 #i2002031##t2002031##k，谢谢你！");
            } else {
                cm.sendOk("咦？数量好像不太够……");
            }
            cm.dispose();
        } else {
            cm.dispose();
        }
    } else {
        cm.dispose();
    }
}
