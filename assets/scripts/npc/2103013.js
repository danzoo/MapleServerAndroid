/*
	This file is part of the OdinMS Maple Story Server
    Copyright (C) 2008 Patrick Huy <patrick.huy@frz.cc>
		       Matthias Butz <matze@odinms.de>
		       Jan Christian Meyer <vimes@odinms.de>

    This program is free software: you can redistribute it and/or modify
    it under the terms of the GNU Affero General Public License as
    published by the Free Software Foundation version 3 as published by
    the Free Software Foundation. You may not use, modify or distribute
    this program under any other version of the GNU Affero General Public
    License.

    This program is distributed in the hope that it will be useful,
    but WITHOUT ANY WARRANTY; without even the implied warranty of
    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
    GNU Affero General Public License for more details.

    You should have received a copy of the GNU Affero General Public License
    along with this program.  If not, see <http://www.gnu.org/licenses/>.
*/
var status = 0;
var selected = -1;
var party = 0;

function start() {
    cm.sendOk("金字塔组队任务目前无法使用。");
    cm.dispose();
}

/*function start() {
	status = -1;
	var text = "You should NOT talk to this NPC in this map.";
	if (cm.getMapId() == 926020001)
		text = "Stop! You've succesfully passed Nett's test. By Nett's grace, you will now be given the opportunity to enter Pharaoh Yeti's Tomb. Do you wish to enter it now?\r\n\r\n#b#L0# Yes, I will go now.#l\r\n#L1# No, I will go later.#l";
	else if (cm.getMapId() == 926010000)
		text = "I am Duarte.\r\n\r\n#b#L0# Ask about the Pyramid.#l\r\n#e#L1# Enter the Pyramid.#l#n\r\n\r\n#L2# Find a Party.#l\r\n\r\n#L3# Enter Pharaoh Yeti's Tomb.#l\r\n#L4# Ask about Pharaoh Yeti's treasures.#l\r\n#L5# Receive the <Protector of Pharaoh> Medal.#l";
	else 
		text = "Do you want to forfeit the challenge and leave?\r\n\r\n#b#L0# Leave#l";
		
	cm.sendSimple(text);
}
*/

function action(mode, type, selection) {
    if (mode == 0 && type == 0) {
        status--;
    } else if (mode < 0 || (type == 4 && mode == 0)) {
        cm.dispose();
        return;
    } else {
        status++;
    }

    if (cm.getMapId() == 926010000) {
        if (status == 0) {
            if (selection > -1) {
                selected = selection;
            }
            if (selection == 0 || selected == 0) {
                cm.sendNext("这是混沌与复仇之神奈特的金字塔。长久以来它一直深埋在沙漠中，但奈特命令它重回地面。如果你不怕混乱，也不怕可能丢掉性命，可以去挑战沉睡在金字塔内的法老白雪人。无论结果如何，选择权都在你手里。");
            } else if (selection == 1) {
                cm.sendSimple("不怕奈特之怒的愚者们，现在是决定命运的时候了！\r\n\r\n#b#L0# 独自进入。#l\r\n#L1# 与2人以上的队伍一起进入。#l");
            } else if (selection == 2) {
                cm.openUI(0x16);
                cm.showInfoText("使用组队搜索（快捷键 O）窗口，随时随地寻找队伍！");
                cm.dispose();
            } else if (selection == 3) {
                cm.sendSimple("你带来了什么宝石？\r\n\r\n#L0##i4001322# #t4001322##l\r\n#L1##i4001323# #t4001323##l\r\n#L2##i4001324# #t4001324##l\r\n#L3##i4001325# #t4001325##l");
            } else if (selection == 4) {
                cm.sendNext("在法老白雪人的墓穴里，只要证明你有能力击败法老的克隆体#b法老小白雪人#k，就能获得#e#b#t2022613##k#n。那个盒子里藏着非常特别的宝物，就是#e#b#t1132012##k#n。\r\n#i1132012:# #t1132012#\r\n\r\n如果你还能在地狱模式中活下来，就能获得#e#b#t1132013##k#n。\r\n\r\n#i1132013:# #t1132013#\r\n\r\n当然，奈特可不会让这种事轻易发生。");
            } else if (selection == 5) {
                var progress = cm.getQuestProgressInt(29932);
                if (progress >= 50000) {
                    cm.dispose();
                } else {
                    cm.sendNext("");
                }

            }
        } else if (status == 1) {
            if (selected == 0) {
                cm.sendNextPrev("进入金字塔后，你将面对奈特的怒火。看你也不像很机灵的样子，我就给你几条建议和规则，好好记住。#b\r\n\r\n1. 小心别让#e#r行动条#b#n下降。保持行动条的唯一方法就是不停地战斗。\r\n2. 失败的人会付出惨痛代价。小心不要出现任何#r失误#b。\r\n3. 小心身上带有#v04032424#标记的法老小白雪人。要是误攻击了它，你一定会后悔。\r\n4. 合理使用击败怪物后获得的技能。");
            } else if (selected == 1) {
                party = selection;
                cm.sendSimple("不畏死亡残酷的你们，做出选择吧！\r\n#L0##i3994115##l#L1##i3994116##l#L2##i3994117##l#L3##i3994118##l");
            } else if (selected == 3) {
                if (selection == 0) {
                    if (cm.haveItem(4001322)) {
                        return;
                    }
                } else if (selection == 1) {
                    if (cm.haveItem(4001323)) {
                        return;
                    }
                } else if (selection == 2) {
                    if (cm.haveItem(4001324)) {
                        return;
                    }
                } else if (selection == 3) {
                    if (cm.haveItem(4001325)) {
                        return;
                    }
                }
                cm.sendOk("进入法老白雪人的墓穴需要一颗宝石。你确定你带着宝石吗？");
                cm.dispose();
            } else if (selected == 5) {
            } else {
                cm.dispose();
            }
        } else if (status == 2) {
            if (selected == 0) {
                cm.sendNextPrev("能够承受奈特之怒的人将获得荣耀，失败者则会迎来毁灭。我能给的建议就这些了，剩下的就看你自己了。");
            } else if (selected == 1) {
                var mode = "EASY";
                //Finish this
                var pqparty = cm.getPlayer().getParty();
                if (party == 1) {
                    if (pqparty == null) {
                        cm.sendOk("请先组建好队伍。");//BE NICE
                        cm.dispose();
                        return;
                    } else {
                        if (pqparty.getMembers().size() < 2) {
                            cm.sendOk("再多找些队员……");
                            cm.dispose();
                            return;
                        } else {
                            var i = 0;
                            for (var a = 0; a < pq.getMembers().size(); a++) {
                                var pqchar = pq.getMembers().get(a);
                                if (i > 1) {
                                    break;
                                }
                                if (pqchar != null && pqchar.getMapId() == 926010000) {
                                    i++;
                                }
                            }
                            if (i < 2) {
                                cm.sendOk("请确保当前地图中有2名以上队员。");
                                cm.dispose();
                                return;
                            }
                        }
                    }
                }

                if (cm.getPlayer().getLevel() < 40) {
                    cm.sendOk("必须达到40级以上才能进入这个组队任务。");
                    cm.dispose();
                    return;
                }
                if (selection < 3 && cm.getPlayer().getLevel() > 60) {
                    cm.sendOk("只有60级以上的玩家才能进入地狱模式。");
                    cm.dispose();
                    return;
                }
                if (selection == 1) {
                    mode = "NORMAL";
                } else if (selection == 2) {
                    mode = "HARD";
                } else if (selection == 3) {
                    mode = "HELL";
                }

                if (!cm.createPyramid(mode, party == 1)) {
                    cm.sendOk("该模式的所有房间都满了，请稍后再试或换一个频道 :)");
                }
                cm.dispose();
            }
        } else if (status == 3) {
            cm.dispose();
        }
    } else if (cm.getMapId() == 926020001) {
        if (status == 0) {
            if (selection == 0) {
                cm.dispose();
            }//:(
            else if (selection == 1) {
                cm.sendNext("我会给你法老白雪人的宝石。持有这颗宝石就能随时进入法老白雪人的墓穴。请确认你的其它栏至少有1个空位。");
            }

        } else if (status == 1) {
            var itemid = 4001325;
            if (cm.getPlayer().getLevel() >= 60) {
                itemid = 4001325;
            }
            if (cm.canHold(itemid)) {
                cm.gainItem(itemid);
                cm.warp(926010000);
            } else {
                cm.showInfoText("领取奖励前，你的其它栏必须至少有1个空位。");
            }

            cm.dispose();
        }
    } else {
        cm.warp(926010000);
        cm.getPlayer().setPartyQuest(null);
        cm.dispose();
    }
}/*Do you want to forfeit the challenge and leave?

Your allotted time has passed. Do you want to leave now?



*/