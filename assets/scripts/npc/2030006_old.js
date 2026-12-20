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
status = -1;
//Need more questions.
quest = ["以下哪位NPC不会出现在金银岛的魔法密林？#b\r\n#L0#赛恩\r\n#L1#弗兰索瓦\r\n#L2#老汉斯\r\n#L3#妖精艾温\r\n#L4#露尔", "在神秘岛你遇不到以下哪种怪物……？#b\r\n#L0#白牙怪\r\n#L1#鳄鱼\r\n#L2#雪人\r\n#L3#狼人\r\n#L4#星光精灵", "以下哪种怪物等级最高……？#b\r\n#L0#章鱼\r\n#L1#漂漂猪\r\n#L2#绿蘑菇\r\n#L3#斧木妖\r\n#L4#绿水灵", "在冒险岛中，以下哪组药水与效果不匹配……？#b\r\n#L0#圣水 - 解除诅咒或封印状态。\r\n#L1#清晨之露 - 恢复3000 MP\r\n#L2#汉堡包 - 恢复400 HP\r\n#L3#沙拉 - 恢复200 MP\r\n#L4#蓝色药水 - 恢复100 MP", "以下哪个NPC与宠物毫无关系……？#b\r\n#L0#科洛伊\r\n#L1#妖精玛丽\r\n#L2#驯兽师弗罗德\r\n#L3#比休斯\r\n#L4#杜弗斯"];
ans = [4, 1, 3, 1, 3];
rand = parseInt(Math.random() * quest.length);

function start() {
    if (cm.getPlayer().gotPartyQuestItem("JBQ") && !cm.haveItem(4031058)) {
        if (cm.haveItem(4005004)) {
            if (!cm.canHold(4031058)) {
                cm.sendNext("在接受这个试炼之前，请确保背包的其他栏拥有一个空位。");
            } else {
                cm.sendNext("好的...我将会在这里测试你的智慧。正确地回答所有问题，你就可以通过测试。但只要你答错一回，就必须从头来过。好的，让我们开始吧。");
                return;
            }
        } else {
            cm.sendNext("带一个#b#t4005004##k来，我才能继续提问。");
        }
    }
    cm.dispose();
}

function action(mode, type, selection) {
    status++;
    if (mode != 1) {
        cm.dispose();
        return;
    }
    if (status == 0) {
        cm.gainItem(4005004, -1);
    }
    if (status > 0) {
        if (selection != ans[rand]) {
            cm.sendNext("这道题答错了。");
            cm.dispose();
            return;
        }
    }
    while (quest[rand] === "" && status <= 4) {
        rand = parseInt(Math.random() * quest.length);
    }
    if (status <= 4) {
        cm.sendSimple("这是第 " + (status + 1) + (status == 0 ? "" : status == 1 ? "" : status == 2 ? "" : "") + " 题。" + quest[rand]);
        quest[rand] = "";
    } else {
        cm.sendOk("好的，你答对了所有问题。你的智慧得到了证实。\r\n带着这串项链回去吧。");
        cm.gainItem(4031058, 1);
        cm.dispose();
    }
}