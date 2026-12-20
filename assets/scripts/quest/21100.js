var status = -1;

function start(mode, type, selection) {
    if (mode == 0 && type == 0) {
        status--;
    } else if (mode == -1) {
        qm.dispose();
        return;
    } else {
        status++;
    }
    if (status == 0) {
        qm.sendNext("和黑魔法师决斗的英雄...几乎没有任何相关的记录保存下来。预言书上也只是记录着有五名英雄，但是没有任何和外貌有关的资料，你自己什么都想不起来吗？", 8);
    } else if (status == 1) {
        qm.sendNextPrev("什么都想不起来...我好像磕到脑壳了。", 2);
    } else if (status == 2) {
        qm.sendNextPrev("磕到脑壳了吗...黑魔法师的诅咒不会那么容易就被解除。可是即便如此，英雄您和过去之间应该有什么连结才对。到底有什么武器呢？嗯...打架打得武器和衣服都不见了？？...啊！对了！ #b武器#k！", 8);
    } else if (status == 3) {
        qm.sendNextPrev("武器？", 2);
    } else if (status == 4) {
        qm.sendNextPrev("之前在冰雪中挖掘英雄时曾经找到一些厉害的武器。当时推测应该是英雄使用过的东西，因此保存在村庄中央。您经过时没看到吗？ #b#p1201001##k... \r\r#i4032372#\r\r长成这样...", 8);
    } else if (status == 5) {
        qm.sendNextPrev("当时我就觉得很奇怪，有把 #p1201001# 就劈在村庄里面...这在风水上可不太好，不知道的还以为这里被盘古劈过。", 2);
    } else if (status == 6) {
        qm.sendAcceptDecline("没错，就是这样。根据记载，英雄的武器会认出它真正的主人。如果你是曾经使用过#p1201001#的那位英雄，那么当你抓住#p1201001#时，#p1201001#就会有所反应。请去找#b#p1201001#并点击它#k。");
    } else if (status == 7) {
        if (mode == 0 && type == 15) {
            qm.sendNext("你还在等什么？我保证，就算#p1201001#对你毫无反应，我也不会失望。请赶快过去抓住#p1201001#，只要#b点击#k它就行。", 8);
        } else {
            qm.forceCompleteQuest();
            qm.sendOk("假如 #p1201001#有反应的话，您就是使用#p1201001#的英雄 #b战神！#k。", 8);
            qm.showIntro("Effect/Direction1.img/aranTutorial/ClickPoleArm");
        }
    } else if (status == 8) {
        qm.dispose();
    }
}