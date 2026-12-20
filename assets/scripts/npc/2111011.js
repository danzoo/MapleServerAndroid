// NPC - Wall
// Location: Magatia - Home of the Missing Alchemist
// Used to handle quest 3311 - Clue

var status;

function start() {
    status = -1;
    action(1, 0, 0);
}

function action(mode, type, selection) {
    if (mode == -1) {
        cm.dispose();
    } else {
        if (mode == 0 && type > 0) {
            cm.dispose();
            return;
        }
        if (mode == 1) {
            status++;
        } else {
            status--;
        }

        if (!cm.isQuestStarted(3311)) {
            cm.dispose();
            return;
        }

        if (status == 0) {
            cm.sendYesNo("在密密麻麻的蜘蛛网后面，有一面墙，上面似乎写着什么。也许你该仔细看看那面墙？");
        }
        else if (status == 1) {
            cm.setQuestProgress(3311, 5);
            cm.sendOk("在一面满是涂鸦的墙上，好像有一句话特别显眼。#b它呈吊坠的形状……#k这是什么意思呢？");
        }
        else {
            cm.dispose();
        }
    }
}