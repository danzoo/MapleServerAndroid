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
/* Aran lv 200 mount quest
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
            qm.sendNext("咕，这是你的狼朋友……你知道吗，我能感觉到它体内蕴藏着某种力量。太棒了，也许能唤醒点什么来？", 9);
        } else if (status == 1) {
            qm.sendNextPrev("等等，你能做到吗?", 3);
        } else if (status == 2) {
            qm.sendAcceptDecline("当然，没问题！准备好了就告诉我！", 9);
        } else {
            qm.forceStartQuest();
            qm.dispose();
        }
    }
}

function end(mode, type, selection) {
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
            if (!qm.haveItemWithId(1902017, false)) {
                qm.sendNext("在开始进化之前，你必须先解开狼的尾巴.");
                qm.dispose();
                return;
            }

            qm.sendNext("看招，吊矛轰炸！这就是吊矛的威力！！");
        } else if (status == 1) {
            qm.forceCompleteQuest();

            qm.gainItem(1902017, -1);
            qm.gainItem(1902018, 1);

            qm.dispose();
        }
    }
}