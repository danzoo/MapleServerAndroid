var status = -1;

function end(mode, type, selection) {
    status++;
    if (mode == 0 && type == 0) {
        status -= 2;
    } else if (mode != 1) {
        //if (mode == 0)
        qm.sendNext("#b(您需要考虑一下...)#k");
        qm.dispose();
        return;
    }

    if (status == 0) {
        qm.sendNext("哟，兄弟们~你杀掉 #o9001013# 了？哈哈哈……酷啊。听着，现在把红玉给我看看，我必须把它带在身上，然后……等等，你怎么了？别告诉我……你没带回来！");
    } else if (status == 1) {
        qm.sendNextPrev("什么？！您真的没有带回《红玉》吗？为什么？你把这事给忘了？啊……到底怎么回事……？");
    } else if (status == 2) {
        qm.sendNextPrev("可恶，可恶，我太难受了。我要走了……见鬼，不要！不！……该死……可恶！");
    } else if (status == 3) {
        qm.sendNextPrev("就算你现在回去找，小偷也早就溜了，你还是重新弄一个吧。你以前做过，所以你知道怎么弄，对吧？快去。。。");
    } else if (status == 4) {
        qm.sendNextPrev("\r\n\r\n\r\n你完蛋了！！");
    } else if (status == 5) {
        qm.sendNextPrev("……没有希望，没有梦想……不要啊啊啊！！");
    } else if (status == 6) {
        qm.completeQuest();
        qm.sendNextPrev("#b(吊矛快开始要吃人了，我还是快点溜吧。也许利琳能做点什么.)", 2);
    } else if (status == 7) {
        qm.dispose();
    }
}