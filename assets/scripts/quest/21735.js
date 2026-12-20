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
            qm.sendNext("阿兰，自从人偶师袭击我之后，我就一直觉得把#b#t4032323##k放在这里由我一个人保管太危险了。所以，我需要你把这颗宝石送给里恩的#r#p1201000##k，她会知道该怎么处理。");
        } else if (status == 1) {
            if (!qm.canHold(4032323, 1)) {
                qm.sendNext("在收到物品之前，请在您的背包库存上腾出一个空位。");
                qm.dispose();
                return;
            }

            if (!qm.haveItem(4032323, 1)) {
                qm.gainItem(4032323, 1);
            }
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
            if (qm.haveItem(4032323, 1)) {
                qm.sendNext("是#r#p1002104##k把#b#t4032323##k送到这里来保管的吗？谢天谢地，这颗宝石放在这里确实比金银岛其他地方都安全。谢谢你，#b#h0##k。");
            } else {
                qm.dispose();
            }
        } else if (status == 1) {
            qm.gainItem(4032323, -1);
            qm.gainExp(6037);
            qm.forceCompleteQuest();

            qm.dispose();
        }
    }
}