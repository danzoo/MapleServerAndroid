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

        if (status == 0) {
            qm.sendNext("利琳也是事件的相关人，而且对于英雄曾经生活过的那个年代，没有人比利琳更了解，所以应该经常和#b利琳共享情报#k，有事情最好也找她商量。");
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
            qm.sendNext("哦，你好 #h0#！你绝对想不到我刚刚发现了什么。这是你失去的技能之一……什么，天空之城的封印被黑色之翼偷走了？哎呀……");
        } else if (status == 1) {
            qm.sendNext("天空之城封印石啊......原来如此，这下可以肯定黑色之翼的目标果然是封印石，而且封印石不止一个。这是一个很重要的情报。");
        } else if (status == 2) {
            qm.forceCompleteQuest();
            qm.teachSkill(21100004, 0, 20, -1); // combo smash
            qm.dispose();
        }
    }
}
