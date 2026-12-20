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
/* 
	Quest: Hughes the Fuse's Basic of Theory of Science
 */

var status = -1;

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
            qm.sendNext("我要教你科学理论的基础知识。");
        } else if (status == 1) {
            qm.sendNextPrev("炼金术不符合科学原理。所有物质都由分子组成。不论是物理变化还是化学变化,实质上是分子或原子重新排列和组合，以此定义一个物品的各种属性。");
        } else if (status == 2) {
            qm.sendNextPrev("所以必须能够研究清楚物质构成的每个组成部分，才能够判断实验是否最终会失败。");
        } else if (status == 3) {
            qm.sendNextPrev("记住这一点：科学的主要观点是质量守恒定律，能量既不会凭空消失,也不会凭空产生，#b理解过程#k这会产生结果，而不仅仅是随意丢弃尝试。");
        } else if (status == 4) {
            qm.sendNextPrev("已经说清楚了，对吧？很好，那么下课了。解散。");
        } else if (status == 5) {
            qm.gainMeso(-10000);

            qm.forceCompleteQuest();
            qm.dispose();
        }
    }
}