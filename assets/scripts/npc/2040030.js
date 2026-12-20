/* Author: aaroncsn <MapleSea Like, Need to add creation of minigame>
	NPC Name: 		Wisp
	Map(s): 		Ludibrium: Eos Tower Entrance(220000400)
	Description: 		Pet Master
*/

function start() {
    status = -1;
    action(1, 0, 0);
}

function action(mode, type, selection) {

    if (mode == -1) {
        cm.dispose();
    } else {
        if (status >= 0 && mode == 0) {
            cm.dispose();
            return;
        }
        if (mode == 1) {
            status++;
        } else {
            status--;
        }

        if (status == 0) {
            cm.sendSimple("你好，我是金银岛大魔法师#b妖精玛丽#k的弟子。妖精玛丽把我召唤到这里，看看玩具城的宠物们是否被好好照顾。有什么可以帮你的？\r\n#L0##b我的宠物变回玩偶了\r\n请帮帮我让它重新动起来！#k#l\r\n#L1##b请告诉我更多关于宠物的知识。#k#l\r\n#L2##b我该怎么养宠物？#k#l\r\n#L3##b宠物也会死吗？#k#l\r\n#L4##b褐色小猫和黑色小猫的指令是什么？#k#l\r\n#L5##b褐色小狗的指令是什么？#k#l\r\n#L6##b粉红兔子和白色兔子的指令是什么？#k#l\r\n#L7##b小怪猫的指令是什么？#k#l\r\n#L8##b哈士奇的指令是什么？#k#l\r\n#L9##b黑小猪的指令是什么？#k#l\r\n#L10##b熊猫的指令是什么#k#l\r\n#L11##b恐龙王子和恐龙公主的指令是什么？#k#l\r\n#L12##b圣诞鹿的指令是什么？#k#l\r\n#L13##b猴子的指令是什么？#k#l\r\n#L14##b机器人的指令是什么？#k#l\r\n#L15##b大象的指令是什么？#k#l\r\n#L16##b小金猪的指令是什么？#k#l\r\n#L17##b小企企的指令是什么？#k#l\r\n#L18##b小白雪人的指令是什么？#k#l\r\n#L19##b蝙蝠怪的指令是什么？\r\n#L20##b宝贝龙的指令是什么？#k#l\r\n#L21##b绿龙、红龙、蓝龙的指令是什么？#k#l\r\n#L22##b黑龙的指令是什么？#k#l\r\n#L23##b雪娃娃的指令是什么？#k#l\r\n#L24##b齐天大圣的指令是什么？#k#l\r\n#L25##b鬼灵精怪的指令是什么？#k#l\r\n#L26##b水晶银圣诞鹿的指令是什么？#k#l\r\n#L27##b罗伯的指令是什么？#k#l\r\n#L28##b白鸭的指令是什么？#k#l\r\n#L29##b品克缤的指令是什么？#k#l\r\n#L30##b刺猬的指令是什么？#k#l");
        } else if (status == 1) {
            if (selection == 0) {
                cm.sendNext("我是威斯普，正在继续妖精玛丽师父交给我的研究。玩具城这里的宠物好像也很多。我得回去继续研究了，失陪一下……");
                cm.dispose();
            } else if (selection == 1) {
                cm.sendNext("嗯，关于宠物你一定有很多问题。很久以前，有个叫#b科洛伊#k的人把生命之水洒在玩偶上，并施了魔法，创造出了会动的魔法动物。听起来难以置信，但它确实是由玩偶变成的活物。它们非常聪明，也很听人的话。");
            } else if (selection == 2) {
                cm.sendNext("根据你下达的指令，宠物会喜欢、讨厌，或表现出各种不同的反应。如果你给宠物下指令，它乖乖照做，你们的亲密度就会上升。双击宠物，就能查看亲密度、等级、饱腹度等等……");
            } else if (selection == 3) {
                cm.sendNext("死掉啊……其实它们严格来说并不是真正的活物，所以我也不确定用“死”来形容对不对。它们是被我的魔法和生命之水赋予生命的玩偶。当然，活着的时候，它们就像真正的小动物一样……");
            } else if (selection == 4) {
                cm.sendNext("这些是#r褐色小猫和黑色小猫#k的指令。指令旁标注的是宠物能够回应该指令所需的等级。\r\n#bsit#k（等级 1 ~ 30）\r\n#bbad, no, badgirl, badboy#k（等级 1 ~ 30）\r\n#bstupid, ihateyou, dummy#k（等级 1 ~ 30）\r\n#biloveyou#k（等级 1~30）\r\n#bpoop#k（等级 1 ~ 30）\r\n#btalk, say, chat#k（等级 10 ~ 30）\r\n#bcutie#k（等级 10 ~ 30）\r\n#bup, stand, rise#k（等级 20 ~ 30）");
                cm.dispose();
            } else if (selection == 5) {
                cm.sendNext("这些是#r褐色小狗#k的指令。指令旁标注的是宠物能够回应该指令所需的等级。\r\n#bsit#k（等级 1 ~ 30）\r\n#bbad, no, badgirl, badboy#k（等级 1 ~ 30）\r\n#bstupid, ihateyou, baddog, dummy#k（等级 1 ~ 30）\r\n#biloveyou#k（等级 1~30）\r\n#bpee#k（等级 10 ~ 30）\r\n#btalk, say, chat, bark#k（等级 10 ~ 30）\r\n#bdown#k（等级 10 ~ 30）\r\n#bup, stand, rise#k（等级 20 ~ 30）");
                cm.dispose();
            } else if (selection == 6) {
                cm.sendNext("这些是#r粉红兔子和白色兔子#k的指令。指令旁标注的是宠物能够回应该指令所需的等级。\r\n#bsit#k（等级 1 ~ 30）\r\n#bbad, no, badgirl, badboy#k（等级 1 ~ 30）\r\n#bup, stand#k（等级 1 ~ 30）\r\n#biloveyou#k（等级 1~30）\r\n#bpoop#k（等级 1 ~ 30）\r\n#btalk, say, chat#k（等级 10 ~ 30）\r\n#bhug#k（等级 10 ~ 30）\r\n#bsleep, sleepy, gotobed#k（等级 20 ~ 30）");
                cm.dispose();
            } else if (selection == 7) {
                cm.sendNext("这些是#r小怪猫#k的指令。指令旁标注的是宠物能够回应该指令所需的等级。\r\n#bsit#k（等级 1 ~ 30）\r\n#bbad, no, badgirl, badboy#k（等级 1 ~ 30）\r\n#bup, stand#k（等级 1 ~ 30）\r\n#biloveyou#k（等级 1~30）\r\n#bpee#k（等级 1 ~ 30）\r\n#btalk, say, chat#k（等级 10 ~ 30）\r\n#bthelook, charisma#k（等级 10 ~ 30）\r\n#bgoodboy, good#k（等级 20 ~ 30）");
                cm.dispose();
            } else if (selection == 8) {
                cm.sendNext("这些是#r哈士奇#k的指令。指令旁标注的是宠物能够回应该指令所需的等级。\r\n#bsit#k（等级 1 ~ 30）\r\n#bbad, no, badgirl, badboy#k（等级 1 ~ 30）\r\n#bstupid, ihateyou, baddog, dummy#k（等级 1 ~ 30）\r\n#biloveyou#k（等级 1 ~ 30）\r\n#bpee#k（等级 1 ~ 30）\r\n#btalk, say, chat, bark#k（等级 10 ~ 30）\r\n#bdown#k（等级 10 ~ 30）\r\n#bup, stand, rise#k（等级 20 ~ 30）");
                cm.dispose();
            } else if (selection == 9) {
                cm.sendNext("这些是#r黑小猪#k的指令。指令旁标注的是宠物能够回应该指令所需的等级。\r\n#bsit#k（等级 1 ~ 30）\r\n#bbad, no, badgirl, badboy#k（等级 1 ~ 30）\r\n#bpoop#k（等级 1 ~ 30）\r\n#biloveyou#k（等级 1~30）\r\n#bpoop#k（等级 1 ~ 30）\r\n#bhand, up, stand#k（等级 1 ~ 30）\r\n#btalk, say, chat, hug#k（等级 10 ~ 30）\r\n#bsmile#k（等级 10 ~ 30）\r\n#blaugh, smile#k（等级 10 ~ 30）\r\n#bcharisma, sleep, sleepy, gotobed#k（等级 20~30）");
                cm.dispose();
            } else if (selection == 10) {
                cm.sendNext("这些是#r熊猫#k的指令。指令旁标注的是宠物能够回应该指令所需的等级。\r\n#bsit#k（等级 1 ~ 30）\r\n#bbad, no, badgirl, badboy#k（等级 1 ~ 30）\r\n#biloveyou#k（等级 1 ~ 30）\r\n#bpee#k（等级 1 ~ 30）\r\n#bup, stand, hug#k（等级 1 ~ 30）\r\n#btalk, chat#k（等级 10 ~ 30）\r\n#bplay#k（等级 20 ~ 30）\r\n#bmeh, bleh#k（等级 10 ~ 30）\r\n#bsleep, sleepy, gotobed#k（等级 20 ~ 30）");
                cm.dispose();
            } else if (selection == 11) {
                cm.sendNext("这些是#r恐龙王子和恐龙公主#k的指令。指令旁标注的是宠物能够回应该指令所需的等级。\r\n#bsit#k（等级 1 ~ 30）\r\n#bbad, no,, stupid, ihateyou, badboy, badgirl#k（等级 1 ~ 30）\r\n#biloveyou, dummy#k（等级 1 ~ 30）\r\n#bpoop#k（等级 1 ~ 30）\r\n#btalk, chat（等级 10 ~ 30）\r\n#bsmile, laugh#k（等级 1 ~ 30）\r\n#bcutie#k（等级 10 ~ 30）\r\n#bsleep, nap, sleepy#k（等级 20 ~ 30）");
                cm.dispose();
            } else if (selection == 12) {
                cm.sendNext("这些是#r圣诞鹿#k的指令。指令旁标注的是宠物能够回应该指令所需的等级。\r\n#bsit#k（等级 1 ~30） \r\n#bbad, no, badgirl, badboy#k（等级 1~30）\r\n#bup, stand#k（等级 1 ~ 30） \r\n#bstupid, ihateyou, dummy#k（等级 1 ~ 30） \r\n#bmerryxmas, merrychristmas#k（等级 11 ~ 30）\r\n#biloveyou#k（等级 1 ~ 30）\r\n#bpoop#k（等级 1 ~ 30）\r\n#btalk, say, chat#k（等级 11 ~ 30）\r\n#blonely, alone, down, rednose#k（等级 11~30），\r\n#bcutie#k（等级 11 ~ 30）\r\n#bmush, go#k（等级 21 ~ 30）");
                cm.dispose();
            } else if (selection == 13) {
                cm.sendNext("这些是#r猴子#k的指令。指令旁标注的是宠物能够回应该指令所需的等级。\r\n#bsit, rest#k（等级 1 ~ 30）\r\n#bbad, no, badboy, badgirl#k（等级 1 ~ 30）\r\n#bup, stand#k（等级 1 ~ 30）\r\n#biloveyou, pee#k（等级 1 ~ 30）\r\n#btalk, say, chat#k（等级 11 ~ 30）\r\n#bplay, melong#k（等级 11 ~ 30）\r\n#bsleep, sleepy, gotobed#k（等级 21 ~ 30）");
                cm.dispose();
            } else if (selection == 14) {
                cm.sendNext("这些是#r机器人#k的指令。指令旁标注的是宠物能够回应该指令所需的等级。\r\n#bsit, stand, rise#k（等级 1 ~ 30）\r\n#battack, bad, no, badboy#k（等级 1 ~ 30）\r\n#bstupid, ihateyou, dummy#k（等级 1 ~ 30）\r\n#biloveyou, good#k（等级 1 ~ 30）\r\n#bspeak, disguise#k（等级 11 ~ 30）");
                cm.dispose();
            } else if (selection == 15) {
                cm.sendNext("这些是#r大象#k的指令。指令旁标注的是宠物能够回应该指令所需的等级。\r\n#bsit, rest#k（等级 1 ~ 30）\r\n#bbad, no, badboy, badgirl#k（等级 1 ~ 30）\r\n#bup, stand, rise#k（等级 1 ~ 30）\r\n#biloveyou, pee#k（等级 1 ~ 30）\r\n#btalk, say, chat, play#k（等级 11 ~ 30）\r\n#bsleep, sleepy, gotobed#k（等级 21 ~ 30）");
                cm.dispose();
            } else if (selection == 16) {
                cm.sendNext("这些是#r小金猪#k的指令。指令旁标注的是宠物能够回应该指令所需的等级。\r\n#bsit#k（等级 1 ~ 30）\r\n#bbad, no, badboy, badgirl#k（等级 1 ~ 30）\r\n#bpoop, iloveyou#k（等级 1 ~ 30）\r\n#btalk, say, chat#k（等级 11 ~ 30）\r\n#bloveme, hugme#k（等级 11 ~ 30）\r\n#bsleep, sleepy, gotobed#k（等级 21 ~ 30）\r\n#bimpressed, outofhere#k（等级 21 ~ 30）\r\n#broll, showmethemoney#k（等级 21 ~ 30）");
                cm.dispose();
            } else if (selection == 17) {
                cm.sendNext("这些是#r小企企#k的指令。指令旁标注的是宠物能够回应该指令所需的等级。\r\n#bsit#k（等级 1 ~ 30）\r\n#bbad, no, badboy, badgirl#k（等级 1 ~ 30）\r\n#bpoop#k（等级 1 ~ 30）\r\n#bup, stand, rise#k（等级 1 ~ 30）\r\n#biloveyou#k（等级 1 ~ 30）\r\n#btalk, chat, say#k（等级 10 ~ 30）\r\n#bhug, hugme#k（等级 10 ~ 30）\r\n#bwing, hand#k（等级 10 ~ 30）\r\n#bsleep#k（等级 20 ~ 30）\r\n#bkiss, smooch, muah#k（等级 20 ~ 30）\r\n#bfly#k（等级 20 ~ 30）\r\n#bcute, adorable#k（等级 20 ~ 30）");
                cm.dispose();
            } else if (selection == 18) {
                cm.sendNext("这些是#r小白雪人#k的指令。指令旁标注的是宠物能够回应该指令所需的等级。\r\n#bsit#k（等级 1 ~ 30）\r\n#bbad, no, badboy, badgirl#k（等级 1 ~ 30）\r\n#bpoop#k（等级 1 ~ 30）\r\n#bdance, boogie, shakeit#k（等级 1 ~ 30）\r\n#bcute, cutie, pretty, adorable#k（等级 1 ~ 30）\r\n#biloveyou, likeyou, mylove#k（等级 1 ~ 30）\r\n#btalk, chat, say#k（等级 10 ~ 30）\r\n#bsleep, nap#k（等级 10 ~ 30）");
                cm.dispose();
            } else if (selection == 19) {
                cm.sendNext("这些是#r蝙蝠怪#k的指令。指令旁标注的是宠物能够回应该指令所需的等级。\r\n#bliedown#k（等级 1 ~ 30）\r\n#bno|bad|badgirl|badboy#k（等级 1 ~ 30）\r\n#biloveyou|mylove|likeyou#k（等级 1 ~ 30）\r\n#bcute|cutie|pretty|adorable#k（等级 1 ~ 30）\r\n#bpoop#k（等级 1 ~ 30）\r\n#bsmirk|crooked|laugh#k（等级 1 ~ 30）\r\n#bmelong#k（等级 11 ~ 30）\r\n#bgood|thelook|charisma#k（等级 11 ~ 30）\r\n#bspeak|talk|chat|say#k（等级 11 ~ 30）\r\n#bsleep|nap|sleepy#k（等级 11 ~ 30）\r\n#bgas#k（等级 21 ~ 30）");
                cm.dispose();
            } else if (selection == 20) {
                cm.sendNext("这些是#r宝贝龙#k的指令。指令旁标注的是宠物能够回应该指令所需的等级。\r\n#bsit#k（等级 1 ~ 30）\r\n#bno|bad|badgirl|badboy#k（等级 1 ~ 30）\r\n#biloveyou|loveyou#k（等级 1 ~ 30）\r\n#bpoop#k（等级 1 ~ 30）\r\n#bstupid|ihateyou|dummy#k（等级 1 ~ 30）\r\n#bcutie#k（等级 11 ~ 30）\r\n#btalk|chat|say#k（等级 11 ~ 30）\r\n#bsleep|sleepy|gotobed#k（等级 11 ~ 30）");
                cm.dispose();
            } else if (selection == 21) {
                cm.sendNext("这些是#r绿龙、红龙、蓝龙#k的指令。指令旁标注的是宠物能够回应该指令所需的等级。\r\n#bsit#k（等级 15 ~ 30）\r\n#bno|bad|badgirl|badboy#k（等级 15 ~ 30）\r\n#biloveyou|loveyou#k（等级 15 ~ 30）\r\n#bpoop#k（等级 15 ~ 30）\r\n#bstupid|ihateyou|dummy#k（等级 15 ~ 30）\r\n#btalk|chat|say#k（等级 15 ~ 30）\r\n#bsleep|sleepy|gotobed#k（等级 15 ~ 30）\r\n#bchange#k（等级 21 ~ 30）");
                cm.dispose();
            } else if (selection == 22) {
                cm.sendNext("这些是#r黑龙#k的指令。指令旁标注的是宠物能够回应该指令所需的等级。\r\n#bsit#k（等级 15 ~ 30）\r\n#bno|bad|badgirl|badboy#k（等级 15 ~ 30）\r\n#biloveyou|loveyou#k（等级 15 ~ 30）\r\n#bpoop#k（等级 15 ~ 30）\r\n#bstupid|ihateyou|dummy#k（等级 15 ~ 30）\r\n#btalk|chat|say#k（等级 15 ~ 30）\r\n#bsleep|sleepy|gotobed#k（等级 15 ~ 30）\r\n#bcutie, change#k（等级 21 ~ 30）");
                cm.dispose();
            } else if (selection == 23) {
                cm.sendNext("这些是#r雪娃娃#k的指令。指令旁标注的是宠物能够回应该指令所需的等级。\r\n#bstupid, ihateyou, dummy#k（等级 1 ~ 30）\r\n#bloveyou, mylove, ilikeyou#k（等级 1 ~ 30）\r\n#bmerrychristmas#k（等级 1 ~ 30）\r\n#bcutie, adorable, cute, pretty#k（等级 1 ~ 30）\r\n#bbad, no, badgirl, badboy#k（等级 1 ~ 30）\r\n#btalk, chat, say/sleep, sleepy, gotobed#k（等级 10 ~ 30）\r\n#bchang#k（等级 20 ~ 30）");
                cm.dispose();
            } else if (selection == 24) {
                cm.sendNext("这些是#r齐天大圣#k的指令。指令旁标注的是宠物能够回应该指令所需的等级。\r\n#bsit#k（等级 1 ~ 30）\r\n#bno,bad,badgirl,badboy#k（等级 1 ~ 30） \r\n#bpoope#k（等级 1 ~ 30） \r\n#bcutie,adorable,cute,pretty#k（等级 1 ~ 30） \r\n#biloveyou,loveyou,luvyou,ilikeyou,mylove#k（等级 1 ~ 30） \r\n#btalk,chat,say/sleep,sleepy,gotobed#k（等级 10 ~ 30） \r\n#btransform#k（等级 20 ~ 30）");
                cm.dispose();
            } else if (selection == 25) {
                cm.sendNext("这些是#r鬼灵精怪#k的指令。指令旁标注的是宠物能够回应该指令所需的等级。\r\n#bsit#k（等级 1 ~ 30）\r\n#bno|bad|badgirl|badboy#k（等级 1 ~ 30）\r\n#bplaydead, poop#k（等级 1 ~ 30）\r\n#btalk|chat|say#k（等级 1 ~ 30）\r\n#biloveyou, hug#k（等级 1 ~ 30）\r\n#bsmellmyfeet, rockout, boo#k（等级 1 ~ 30）\r\n#btrickortreat#k（等级 1 ~ 30）\r\n#bmonstermash#k（等级 1 ~ 30）");
                cm.dispose();
            } else if (selection == 26) {
                cm.sendNext("这些是#r水晶银圣诞鹿#k的指令。指令旁标注的是宠物能够回应该指令所需的等级。\r\n#bsit#k（等级 1 ~ 30）\r\n#bno|badgirl|badboy#k（等级 1 ~ 30）\r\n#bbleh|joke#k（等级 1~30）\r\n#bdisguise|transform#k（等级 1 ~ 30） \r\n#bawesome|feelgood|lalala#k（等级 1 ~ 30） \r\n#bloveyou|heybabe#k（等级 1 ~ 30） \r\n#btalk|say|chat#k（等级 10 ~ 30） \r\n#bsleep|sleepy|nap|gotobed#k（等级 20 ~ 30）");
                cm.dispose();
            } else if (selection == 27) {
                cm.sendNext("这些是#r罗伯#k的指令。指令旁标注的是宠物能够回应该指令所需的等级。\r\n#bsit#k（等级 1 ~ 30）\r\n#bbad|no|badgirl|badboy#k（等级 1 ~ 30）\r\n#bpoop#k（等级 1 ~ 30）\r\n#bsleep|nap|sleepy|gotobed#k（等级 1 ~ 30） \r\n#btalk|say|chat#k（等级 10 ~ 30） \r\n#biloveyou|mylove|likeyou#k（等级 10 ~ 30） \r\n#bmeh|bleh#k（等级 10 ~ 30） \r\n#bdisguise|change|transform#k（等级 20 ~ 30）");
                cm.dispose();
            } else if (selection == 28) {
                cm.sendNext("这些是#r白鸭#k的指令。指令旁标注的是宠物能够回应该指令所需的等级。\r\n#bsit#k（等级 1 ~ 30） \r\n#bbad|no|badgirl|badboy#k（等级 1 ~ 30） \r\n#bup|stand#k（等级 1 ~ 30） \r\n#bpoop#k（等级 1 ~ 30） \r\n#btalk|chat|say#k（等级 1 ~ 30） \r\n#bhug#k（等级 1 ~ 30） \r\n#bloveyou#k（等级 1 ~ 30） \r\n#bcutie#k（等级 1 ~ 30） \r\n#bsleep#k（等级 1 ~ 30） \r\n#bsmarty（等级 10 ~ 30） \r\n#bdance#k（等级 20 ~ 30） \r\n#bswan#k（等级 20 ~ 30）");
                cm.dispose();
            } else if (selection == 29) {
                cm.sendNext("这些是#r品克缤#k的指令。指令旁标注的是宠物能够回应该指令所需的等级。\r\n#bsit#k（等级 1 ~ 30） \r\n#bbad|no|badgirl|badboy|poop#k（等级 1 ~ 30） \r\n#blazy|dummy|ihateyoutalk|chat|say|mumbleiloveyou|hugme|loveyou|#k（等级 1 ~ 30） \r\n#bshake|music|charmbleh|joke|boo#k（等级 20 ~ 30） \r\n#bgotobed|sleep|sleepypoke|stinky|dummy|ihateyou#k（等级 20 ~ 30）\r\n#bkongkong#k（等级 30）");
                cm.dispose();
            } else if (selection == 30) {
                cm.sendNext("这些是#r刺猬#k的指令。指令旁标注的是宠物能够回应该指令所需的等级。\r\n#bsit#k（等级 1 ~ 30）\r\n#bno|bad|badgirl|badboy#k（等级 1 ~ 30）\r\n#bhugcushion|sleep|knit|poop#k（等级 1 ~ 30）\r\n#bcomb|beach#k（等级 10 ~ 30）\r\n#btreeninja|dart#k（等级 20 ~ 30）");
                cm.dispose();
            }
        } else if (status == 2) {
            cm.sendNextPrev("但生命之水只会在世界树的树根最深处流出一点点，所以这些小宝贝不可能永远活着……我知道，这很让人难过……不过就算它再次变回玩偶，也能重新获得生命，所以在它陪着你的时候，请好好对待它。");
        } else if (status == 3) {
            cm.sendNextPrev("对了，给它们下达特殊指令时，它们会有反应。你可以训斥它们，也可以疼爱它们……全看你平时怎么照顾。它们很害怕离开主人，所以请对它们好一点，多给它们一些爱。它们很容易感到难过和孤单……");
            cm.dispose();
        } else if (status == 4) {
            cm.sendNextPrev("多和宠物说话、多关注它，亲密度就会上升，最终整体等级也会提升。随着亲密度提高，宠物的整体等级也会随之提升。等整体等级提高后，也许有一天宠物还能像人一样说上几句话，所以好好培养它吧。当然，这可不是件容易的事……");
        } else if (status == 5) {
            cm.sendNextPrev("它虽然是活的玩偶，但也是有生命的，所以也会感到饥饿。#b饱腹度#k表示宠物的饥饿程度。100是最大值，数值越低，说明宠物越饿。过一段时间后，它甚至不会听从你的指令，还会攻击别人，所以要多加注意。");
        } else if (status == 6) {
            cm.sendNextPrev("没错！宠物不能吃普通人的食物。玩具城里有只叫#b帕特里沙#k的泰迪熊会卖#b宠物食品#k，如果你需要宠物粮食，就去找#b帕特里沙#k吧。提前买好粮食，在宠物真正饿坏之前喂它，是个不错的主意。");
        } else if (status == 7) {
            cm.sendNextPrev("对了，如果你长时间不喂宠物，它会自己回老家。你可以把它从家里带出来再喂，但这样对宠物的健康不太好，所以尽量按时喂它，别让它落到那个地步，好吗？我想这就是全部了。");
            cm.dispose();
        } else if (status == 8) {
            cm.sendNextPrev("过了一段时间……没错，它们就会停下不动。等魔法效果消退、生命之水干涸后，它们就变回玩偶了。但这并不意味着永远停止，只要再浇上生命之水，它就会重新活过来。");
        } else if (status == 9) {
            cm.sendNextPrev("就算它有一天能重新动起来，看到它彻底停下还是很让人难过。请在它们活着、能活动的时候好好对待它们，也要按时喂食。有一个只跟着你、只听你的小生命，难道不是很美好的事吗？");
            cm.dispose();
        }
    }
}