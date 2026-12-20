/*
	This file is part of the OdinMS Maple Story Server
    Copyright (C) 2008 Patrick Huy <patrick.huy@frz.cc> 
                       Matthias Butz <matze@odinms.de>
                       Jan Christian Meyer <vimes@odinms.de>

    This program is free software: you can redistribute it and/or modify
    it under the terms of the GNU Affero General Public License version 3
    as published by the Free Software Foundation. You may not use, modify
    or distribute this program under any other version of the
    GNU Affero General Public License.

    This program is distributed in the hope that it will be useful,
    but WITHOUT ANY WARRANTY; without even the implied warranty of
    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
    GNU Affero General Public License for more details.

    You should have received a copy of the GNU Affero General Public License
    along with this program.  If not, see <http://www.gnu.org/licenses/>.
*/

/* Dr. Rhomes
	Orbis Random/VIP Eye Color Change.
*/
var status = 0;
var beauty = 0;
var colors = Array();

function start() {
    status = -1;
    action(1, 0, 0);
}

function action(mode, type, selection) {
    if (mode < 1) {  // disposing issue with stylishs found thanks to Vcoc
        cm.dispose();
    } else {
        if (mode == 1) {
            status++;
        } else {
            status--;
        }
        if (status == 0) {
            cm.sendSimple("你好我是罗斯博士，天空之城整形医院的美瞳专家。\r\n我的愿望就是通过美瞳让每个人的眼睛都变得清澈，只要你有 #b#t5152011##k 或 #b#t5152014##k，我就能让你的眼睛也闪闪发亮。你的选择是？\r\n#L1#改变瞳色：#i5152011##t5152011##l\r\n#L2#改变瞳色：#i5152014##t5152014##l\r\n#L3#一次性隐形眼镜：#i5152104# (任意颜色)#l");
        } else if (status == 1) {
            if (selection == 1) {
                beauty = 1;
                selectedRegularCoupon()
            } else if (selection == 2) {
                beauty = 2;
                selectedVipCoupon()
            } else if (selection == 3) {
                beauty = 3;
                selectedOneTimeCoupon()
            }
        } else if (status == 2) {
            cm.dispose();
            if (beauty == 1) {
                acceptedRegularCoupon()
            } else if (beauty == 2) {
                selectedVipStyle(selection)
            } else if (beauty == 3) {
                selectedOneTimeStyle(selection)
            }
        }
    }
}

function selectedRegularCoupon() {
    if (cm.getPlayer().getGender() == 0) {
        var current = cm.getPlayer().getFace() % 100 + 20000;
    }
    if (cm.getPlayer().getGender() == 1) {
        var current = cm.getPlayer().getFace() % 100 + 21000;
    }
    colors = Array();
    pushIfItemsExists(colors, [current + 100, current + 300, current + 400, current + 700]);
    cm.sendYesNo("如果使用普通会员卡，你的瞳色将会#r随机#k改变。确定要使用 #b#t5152011##k 来改变你的瞳色吗？");
}

function selectedVipCoupon() {
    if (cm.getPlayer().isMale()) {
        var current = cm.getPlayer().getFace() % 100 + 20000;
    } else {
        var current = cm.getPlayer().getFace() % 100 + 21000;
    }

    colors = Array();
    pushIfItemsExists(colors, [current + 100, current + 300, current + 400, current + 700]);
    cm.sendStyle("使用这里的特制医疗器械，可以预览术后效果。你喜欢哪种瞳色？选择一款你喜欢的风格吧。", colors);
}

function pushIfItemsExists(array, itemidList) {
    for (var i = 0; i < itemidList.length; i++) {
        var itemid = itemidList[i];

        if ((itemid = cm.getCosmeticItem(itemid)) != -1 && !cm.isCosmeticEquipped(itemid)) {
            array.push(itemid);
        }
    }
}

function selectedOneTimeCoupon() {
    if (cm.getPlayer().isMale()) {
        var current = cm.getPlayer().getFace() % 100 + 20000;
    } else {
        var current = cm.getPlayer().getFace() % 100 + 21000;
    }

    colors = Array();
    for (var i = 0; i < 8; i++) {
        var oneTimeCouponId = 5152100 + i
        if (cm.haveItem(oneTimeCouponId)) {
            pushIfItemExists(colors, current + 100 * i);
        }
    }

    if (colors.length == 0) {
        cm.sendOk("你没有可供使用的一次性隐形眼镜。");
        cm.dispose();
        return;
    }

    cm.sendStyle("你喜欢哪种瞳色？选择一款你喜欢的风格吧。", colors);
}

function pushIfItemExists(array, itemid) {
    if ((itemid = cm.getCosmeticItem(itemid)) != -1 && !cm.isCosmeticEquipped(itemid)) {
        array.push(itemid);
    }
}

function acceptedRegularCoupon() {
    var regularCouponItemId = 5152011
    if (cm.haveItem(regularCouponItemId)) {
        cm.gainItem(regularCouponItemId, -1);
        cm.setFace(colors[Math.floor(Math.random() * colors.length)]);
        cm.sendOk("好了，让朋友们赞叹你的新瞳色吧！");
    } else {
        sendLackingCoupon()
    }
}

function selectedVipStyle(selection) {
    var vipCouponItemId = 5152014
    if (cm.haveItem(vipCouponItemId)) {
        cm.gainItem(vipCouponItemId, -1);
        var selectedFace = colors[selection]
        cm.setFace(selectedFace);
        cm.sendOk("好了，让朋友们赞叹你的新瞳色吧！");
    } else {
        sendLackingCoupon()
    }
}

function selectedOneTimeStyle(selection) {
    var selectedFace = colors[selection]
    var color = Math.floor(selectedFace / 100) % 10;

    var oneTimeCouponItemId = 5152100 + color
    if (cm.haveItem(oneTimeCouponItemId)) {
        cm.gainItem(oneTimeCouponItemId, -1);
        cm.setFace(selectedFace);
        cm.sendOk("好了，让朋友们赞叹你的新瞳色吧！");
    } else {
        sendLackingCoupon()
    }
}

function sendLackingCoupon() {
    cm.sendOk("你没有足够的金币来购买会员卡。");
}
