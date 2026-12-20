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

var status;

function start() {
    if (cm.isQuestStarted(3311)) {
        cm.sendOk("这是德朗博士的日记。每一页上都写满了大量公式和冗长的科学内容。但值得注意的是，在最后一篇日记 (3周前)里，总结了一种新型洛伊德的设计模型，从而为它的'面世'做好了最后的准备...这之后就没有任何记录了...", 2);
    }
    cm.dispose();
}