/*
	This file is part of the OdinMS Maple Story Server
    Copyright (C) 2008 Patrick Huy <patrick.huy@frz.cc>
		       Matthias Butz <matze@odinms.de>
		       Jan Christian Meyer <vimes@odinms.de>

    This program is free software: you can redistribute it and/or modify
    it under the terms of the GNU Affero General Public License as published by
    the Free Software Foundation, either version 3 of the License, or
    (at your option) any later version. You may not use, modify or distribute
    this program under any other version of the GNU Affero General Public
    License.

    This program is distributed in the hope that it will be useful,
    but WITHOUT ANY WARRANTY; without even the implied warranty of
    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
    GNU Affero General Public License for more details.

    You should have received a copy of the GNU Affero General Public License
    along with this program.  If not, see <http://www.gnu.org/licenses/>.
*/

// 枫叶旅行社：世界旅行目的地。新加坡、马来西亚和新叶城在数据里都有地图，但没有任何
// 传送门或 NPC 通向它们，从总览大地图又只能看地图信息，所以统一从这里开放入口。
var destinations = [
    [800000000, 3000, "日本的蘑菇神社"],
    [540000000, 10000, "新加坡的中心商务区"],
    [550000000, 10000, "马来西亚的吉隆大都市"],
    [600000000, 10000, "新叶城"]
];

// 这些区域里的地图编号前缀，用来决定“返回”落点。
var travelRegions = [540, 541, 550, 551, 600, 610, 682, 800, 801];

var status = -1;
var choice = -1;

function start() {
    status = -1;
    choice = -1;
    action(1, 0, 0);
}

function isTravelRegion(mapid) {
    var region = Math.floor(mapid / 1000000);

    for (var i = 0; i < travelRegions.length; i++) {
        if (travelRegions[i] == region) {
            return true;
        }
    }

    return false;
}

function action(mode, type, selection) {
    if (mode != 1) {
        cm.dispose();
        return;
    }

    status++;

    if (status == 0) {
        var saved = cm.getPlayer().peekSavedLocation("WORLDTOUR");
        var mapid = cm.getPlayer().getMapId();
        var text = "过腻了一成不变的日常，何不出去换换心情？我们#b枫叶旅行社#k为你推荐#b世界旅行#k！\r\n\r\n";

        if (saved != -1) {
            text += "#L" + destinations.length + "#返回旅行前的地点\r\n";
        } else if (isTravelRegion(mapid)) {
            text += "#L" + destinations.length + "#返回明珠港\r\n";
        }

        for (var i = 0; i < destinations.length; i++) {
            text += "#L" + i + "#" + destinations[i][2] + "（#r" + cm.numberWithCommas(destinations[i][1]) + "金币#k）\r\n";
        }

        cm.sendSimple(text);
    } else if (status == 1) {
        choice = selection;

        if (choice == destinations.length) {
            var back = cm.getPlayer().getSavedLocation("WORLDTOUR");

            if (back == -1) {
                back = 104000000;
            }

            cm.warp(back);
            cm.dispose();
            return;
        }

        if (cm.getMeso() < destinations[choice][1]) {
            cm.sendNext("金币不够，没法去旅行。");
            cm.dispose();
            return;
        }

        cm.sendYesNo("要去#b" + destinations[choice][2] + "#k旅行吗？需要花费#r" + cm.numberWithCommas(destinations[choice][1]) + "金币#k。现在出发吗？");
    } else if (status == 2) {
        var fee = destinations[choice][1];

        if (cm.getMeso() < fee) {
            cm.sendNext("金币不够，没法去旅行。");
            cm.dispose();
            return;
        }

        cm.gainMeso(-fee);

        if (!isTravelRegion(cm.getPlayer().getMapId())) {
            cm.getPlayer().saveLocation("WORLDTOUR");
        }

        cm.warp(destinations[choice][0], 0);
        cm.dispose();
    }
}
