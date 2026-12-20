/*
    This file is part of the HeavenMS MapleStory Server
    Copyleft (L) 2016 - 2019 RonanLana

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

        if (status == 0) {  // thanks ZERO傑洛 for noticing this quest shouldn't need a pw -- GMS-like string data thanks to skycombat
            qm.sendNext("嗯，你有什么事？", 9);
        } else if (status == 1) {
            qm.sendNext("（你把巨型猪笼草的事告诉了她。）", 3);
        } else if (status == 2) {
            qm.sendNext("没事做？那别在这里烦我，走开。", 9);
        } else if (status == 3) {
            qm.sendNext("哦，没错。我也能感觉到你的力量，所以我要把一些东西托付给你。", 3);
        } else if (status == 4) {
            qm.sendNext("……废弃的散步小径？如果巨型猪笼草出现在那里，说明有人正试图进入封印花园！可为什么？更重要的是，是谁？", 9);
        } else if (status == 5) {
            qm.sendNext("封印花园？", 3);
        } else if (status == 6) {
            qm.sendAcceptDecline("我不能告诉你关于封印花园的事。如果你想知道，我得先确认你是否值得知道。你介意我看看你的命运吗？", 9);
        } else if (status == 7) {
            qm.sendOk("好吧，现在让我来看看你的命运。等我一下。");
        } else if (status == 8) {
            qm.forceStartQuest();
            qm.dispose();
        }
    }
}
