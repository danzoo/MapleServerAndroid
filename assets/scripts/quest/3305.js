/*
	QUEST: Re-acquiring Zenumist Cape
	NPC: Carson
*/

var status = -1;

function start(mode, type, selection) {
    if (mode == -1) {
        qm.dispose();
    } else {
        if (mode == 0 && type > 0) {
            qm.dispose();
            return;
        }

        if (mode == 1) {
            status++;
        } else {
            status--;
        }

        if (status == 0) {
            qm.sendNext("原来你把#b蒙特鸠披风#k弄丢了。我可以再给你做一件，不过需要一些材料。");
        } else if (status == 1) {
            qm.sendAcceptDecline("为了制作新的披风，我需要你带来#b5个#t4021003##k、#b10个#t4000021##k和#b10000金币#k。");
        } else if (status == 2) {
            qm.sendOk("等你集齐所有物品再来找我吧。");
            qm.forceStartQuest();
        } else if (status == 3) {
            qm.dispose();
        }
    }
}
