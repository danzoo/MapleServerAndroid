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
    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  
    See the GNU Affero General Public License for more details.

    You should have received a copy of the GNU Affero General Public License
    along with this program.  If not, see <http://www.gnu.org/licenses/>.
*/

/*
	NPC NAME: Cesar (1)
	NPC ID: 2101018
	Author: Vcoc
	Function: AriantPQ
*/

status = -1;

function start() {
    if ((cm.getPlayer().getLevel() < 19 || cm.getPlayer().getLevel() > 30) && !cm.getPlayer().isGM()) {
        cm.sendNext("很抱歉。你的等级不在20~30之间，无法参加。");
        cm.dispose();
        return;
    }
    action(1, 0, 0);
}

function action(mode, type, selection) {
    status++;
    if (status == 4) {
        cm.getPlayer().saveLocation("MIRROR");
        cm.warp(980010000, 3);
        cm.dispose();
    }
    if (mode != 1) {
        if (mode == 0 && type == 0) {
            status -= 2;
        } else {
            cm.dispose();
            return;
        }
    }
    if (status == 0) {
        cm.sendNext("好，我现在就送你去竞技场。希望看到你在赛场上无往不利！");
    } else if (status == 1) {
        cm.sendNextPrev("阿里安特角斗场挑战赛是一项比拼怪物战斗技巧的竞赛。比赛中你的目标不是猎杀怪物，而是要#b从怪物身上削减一定量的 HP，再用宝石吸收它#k。#b最终拥有最多宝石的斗士将赢得比赛。#k");
    } else if (status == 2) {
        cm.sendSimple("如果你是来自#b勇士部落#k、在武术教练门下修炼的强壮勇敢的战士，那么你有没有兴趣参加阿里安特角斗场挑战赛？！\r\n#b#L0# 我很想参加这场精彩的比赛。#l");
    } else if (status == 3) {
        cm.sendNext("好的，我现在就送你去竞技场。希望看到你凯旋而归！");
    }
}