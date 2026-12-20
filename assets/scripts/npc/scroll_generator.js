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
/* NPC: MapleTV / Larry
	
	Exchanger NPC:
	* Scroll generator
        * 
        * @author Ronan Lana
*/

var status;

var jobWeaponRestricted = [[[2043000, 2043100, 2044000, 2044100, 2043200, 2044200]], [[2043000, 2043100, 2044000, 2044100], [2043000, 2043200, 2044000, 2044200], [2044300, 2044400]], [[2043700, 2043800], [2043700, 2043800], [2043700, 2043800]], [[2044500], [2044600]], [[2044700], [2043300]], [[2044800], [2044900]]];
var aranWeaponRestricted = [jobWeaponRestricted[1][2][1]];

var tier1Scrolls = [];
var tier2Scrolls = [2040000, 2040400, 2040500, 2040600, 2040700, 2040800, 2040900];
var tier3Scrolls = [2048000, 2049200, 2041000, 2041100, 2041300, 2040100, 2040200, 2040300];

var typeTierScrolls = [["PAD", "MAD"], ["STR", "DEX", "INT", "LUK", "ACC", "EVA", "Speed", "Jump"], ["PDD", "MDD", "MHP", "MMP"]];

var sgItems = [4003004, 4003005, 4001006, 4006000, 4006001, 4030012];
var sgToBucket = [100, 50, 37.5, 37.5, 37.5, 200];
var mesoToBucket = 2800000;

var sgAppliedItems = [0, 0, 0, 0, 0, 0];
var sgAppliedMeso = 0;

var sgBuckets = 0.0;
var sgBookBuckets = 0.0;
var sgItemBuckets = 0.0;

function start() {
    status = -1;
    action(1, 0, 0);
}

function action(mode, type, selection) {
    if (mode == -1) {
        cm.dispose();
    } else {
        if (mode == 0 && type > 0) {
            cm.dispose();
            return;
        }
        if (mode == 1) {
            status++;
        } else {
            status--;
        }

        if (status == 0) {
            cm.sendNext("这里是MapleTV卷轴生成器广播。放置你在冒险途中获得的物资或金币来兑换奖品！你可以放置#b任意数量的物资#k，但请注意，放置#r不同种类的物资#k，并#r大量投放其中任何一种#k，都能提高获得更好奖励的几率！");
        } else if (status == 1) {
            var sendStr;

            //print("Book: " + sgBookBuckets + " Item: " + sgItemBuckets);

            if (sgItemBuckets > 0.0) {
                sendStr = "根据你当前放置的物品，你已拥有 #r" + sgBuckets + "#k 桶（#r" + (sgItemBuckets < 1.0 ? sgItemBuckets.toFixed(2) : Math.floor(sgItemBuckets)) + "#k 桶物资）可用于领取奖品。请放置物资：";
            } else {
                sendStr = "你还没有放置任何物资。请放置物资：";
            }

            var listStr = "";
            var i;
            for (i = 0; i < sgItems.length; i++) {
                listStr += "#b#L" + i + "##t" + sgItems[i] + "##k";
                if (sgAppliedItems[i] > 0) {
                    listStr += " - " + sgAppliedItems[i];
                }
                listStr += "#l\r\n";
            }

            listStr += "#b#L" + i + "#金币#k";
            if (sgAppliedMeso > 0) {
                listStr += " - " + sgAppliedMeso;
            }
            listStr += "#l\r\n";

            cm.sendSimple(sendStr + "\r\n\r\n" + listStr + "#r#L" + (sgItems.length + 2) + "#领取奖品！#l#k\r\n");
        } else if (status == 2) {
            if (selection == (sgItems.length + 2)) {
                if (sgItemBuckets < 1.0) {
                    cm.sendPrev("你放置的物资还不够。至少放入一桶#b物资#k才能领取奖品。");
                } else {
                    generateRandomScroll();
                    cm.dispose();
                }
            } else {
                var tickSel;
                if (selection < sgItems.length) {
                    tickSel = "个 #b#t" + sgItems[selection] + "##k";
                    curItemQty = cm.getItemQuantity(sgItems[selection]);
                } else {
                    tickSel = "#b金币#k";
                    curItemQty = cm.getMeso();
                }

                curItemSel = selection;
                if (curItemQty > 0) {
                    cm.sendGetText("你想提供多少" + tickSel + "？（#r" + curItemQty + "#k 可用）#k");
                } else {
                    cm.sendPrev("你没有 #rnone#k " + tickSel + " 可用于卷轴生成。点击“#r返回#k”回到主界面。");
                }
            }
        } else if (status == 3) {
            var text = cm.getText();

            try {
                var placedQty = parseInt(text);
                if (isNaN(placedQty) || placedQty < 0) {
                    throw true;
                }

                if (placedQty > curItemQty) {
                    cm.sendPrev("你无法放入指定数量的 #r" + (curItemSel < sgItems.length ? "#t" + sgItems[curItemSel] + "#" : "金币") + "#k（#r" + curItemQty + "#k 可用）。点击“#r返回#k”回到主界面。");
                } else {
                    if (curItemSel < sgItems.length) {
                        sgApplyItem(curItemSel, placedQty);
                    } else {
                        sgApplyMeso(placedQty);
                    }

                    cm.sendPrev("操作成功。点击“#r返回#k”回到主界面。");
                }
            } catch (err) {
                cm.sendPrev("你必须输入正数的物资数量。点击“#r返回#k”回到主界面。");
            }

            status = 2;
        } else {
            cm.dispose();
        }
    }
}

function getJobTierScrolls() {
    var scrolls = [];

    var job = cm.getPlayer().getJob();
    var jobScrolls = jobWeaponRestricted[Math.floor(cm.getPlayer().getJobStyle().getId() / 100)];

    importPackage(Packages.constants.game);
    var jobBranch = GameConstants.getJobBranch(job);
    if (jobBranch >= 2) {
        Array.prototype.push.apply(scrolls, jobScrolls[Math.floor((job.getId() / 10) % 10) - 1]);
    } else {
        for (var i = 0; i < jobScrolls.length; i++) {
            Array.prototype.push.apply(scrolls, jobScrolls[i]);
        }
    }

    return scrolls;
}

function getScrollTypePool(rewardTier) {
    var scrolls = [];
    switch (rewardTier) {
        case 1:
            if (cm.getPlayer().isAran()) {
                Array.prototype.push.apply(scrolls, aranWeaponRestricted);
            } else {
                Array.prototype.push.apply(scrolls, getJobTierScrolls());
            }

            Array.prototype.push.apply(scrolls, tier1Scrolls);
            break;
        case 2:
            Array.prototype.push.apply(scrolls, tier2Scrolls);
            break;
        default:
            Array.prototype.push.apply(scrolls, tier3Scrolls);
    }

    return scrolls;
}

function getScrollTier(scrollStats) {
    for (var i = 0; i < typeTierScrolls.length; i++) {
        for (var j = 0; j < typeTierScrolls[i].length; j++) {
            if (scrollStats.get(typeTierScrolls[i][j]) > 0) {
                return i + 1;
            }
        }
    }

    return 4;
}

function getScrollSuccessTier(scrollStats) {
    var prop = scrollStats.get("success");

    importPackage(Packages.config);
    if (prop > 90) {
        return 3;
    } else if (prop < 50) {
        return YamlConfig.config.server.SCROLL_CHANCE_ROLLS > 2 ? 2 : 1;
    } else {
        return YamlConfig.config.server.SCROLL_CHANCE_ROLLS > 2 ? 1 : 2;
    }
}

function getAvailableScrollsPool(baseScrolls, rewardTier, successTier) {
    var scrolls = [];
    importPackage(Packages.server);
    var ii = ItemInformationProvider.getInstance();

    for (var i = 0; i < baseScrolls.length; i++) {
        for (var j = 0; j < 100; j++) {
            var scrollid = baseScrolls[i] + j;
            var scrollStats = ii.getEquipStats(scrollid);
            if (scrollStats != null && ii.getScrollReqs(scrollid).isEmpty()) {
                var scrollTier = getScrollTier(scrollStats);
                if (scrollTier == rewardTier && successTier == getScrollSuccessTier(scrollStats)) {
                    scrolls.push(scrollid);
                }
            }
        }
    }

    return scrolls;
}

// passive tier buckets...

function getLevelTier(level) {
    return Math.floor((level - 1) / 15) + 1;
}

function getPlayerCardTierPower() {
    var cardset = cm.getPlayer().getMonsterBook().getCardSet();
    var countTier = [0, 0, 0, 0, 0, 0, 0, 0, 0];

    for (var iterator = cardset.iterator(); iterator.hasNext();) {
        var ce = iterator.next();

        var cardid = ce.getKey();
        var ceTier = Math.floor(cardid / 1000) % 10;
        countTier[ceTier] += ce.getValue();

        if (ceTier >= 8) {  // is special card
            importPackage(Packages.server.life);
            importPackage(Packages.server);
            var mobLevel = LifeFactory.getMonsterLevel(ItemInformationProvider.getInstance().getCardMobId(cardid));
            var mobTier = getLevelTier(mobLevel) - 1;

            countTier[mobTier] += (ce.getValue() * 1.2);
        }
    }

    return countTier;
}

function calculateMobBookTierBuckets(tierSize, playerCards, tier) {
    if (tier < 1) {
        return 0.0;
    }

    tier--; // started at 1
    var tierHitRate = playerCards[tier] / (tierSize[tier] * 5);
    if (tierHitRate > 0.5) {
        tierHitRate = 0.5;
    }

    return tierHitRate * 4;
}

function calculateMobBookBuckets() {
    var book = cm.getPlayer().getMonsterBook();
    var bookLevelMult = 0.9 + (0.1 * book.getBookLevel());

    var playerLevelTier = getLevelTier(cm.getPlayer().getLevel());
    if (playerLevelTier > 8) {
        playerLevelTier = 8;
    }

    importPackage(Packages.client);
    var tierSize = MonsterBook.getCardTierSize();
    var playerCards = getPlayerCardTierPower();

    var prevBuckets = calculateMobBookTierBuckets(tierSize, playerCards, playerLevelTier - 1);
    var currBuckets = calculateMobBookTierBuckets(tierSize, playerCards, playerLevelTier);

    return (prevBuckets + currBuckets) * bookLevelMult;
}

function recalcBuckets() {
    sgBookBuckets = calculateMobBookBuckets();
    sgItemBuckets = calculateSuppliesBuckets();

    var buckets = sgBookBuckets + sgItemBuckets;
    if (buckets > 6.0) {
        sgBuckets = 6;
    } else {
        sgBuckets = Math.floor(buckets);
    }
}

// variable buckets...

function sgApplyItem(idx, amount) {
    if (sgAppliedItems[idx] != amount) {
        sgAppliedItems[idx] = amount;
        recalcBuckets();
    }
}

function sgApplyMeso(amount) {
    if (sgAppliedMeso != amount) {
        sgAppliedMeso = amount;
        recalcBuckets();
    }
}

function calculateSuppliesBuckets() {
    var suppliesHitRate = 0.0;
    for (var i = 0; i < sgItems.length; i++) {
        suppliesHitRate += sgAppliedItems[i] / sgToBucket[i];
    }
    suppliesHitRate *= 2;

    suppliesHitRate += (sgAppliedMeso / mesoToBucket);
    return suppliesHitRate;
}

function calculateScrollTiers() {
    var buckets = sgBuckets;
    var tiers = [0, 0, 0];
    while (buckets > 0) {
        var pool = [];
        for (var i = 0; i < tiers.length; i++) {
            if (tiers[i] < 2) {
                pool.push(i);
            }
        }

        var rnd = pool[Math.floor(Math.random() * pool.length)];

        tiers[rnd]++;
        buckets--;
    }

    // normalize tiers
    for (var i = 0; i < tiers.length; i++) {
        tiers[i] = 3 - tiers[i];
    }

    return tiers;
}

function getRandomScrollFromTiers(tiers) {
    var typeTier = tiers[0], subtypeTier = tiers[1], successTier = tiers[2];
    var scrollTypePool = getScrollTypePool(typeTier);
    var scrollPool = getAvailableScrollsPool(scrollTypePool, subtypeTier, successTier);

    if (scrollPool.length > 0) {
        return scrollPool[Math.floor(Math.random() * scrollPool.length)];
    } else {
        return -1;
    }
}

function getRandomScrollFromRightPermutations(tiers) {
    for (var i = 2; i >= 0; i--) {
        for (var j = i - 1; j >= 0; j--) {
            if (tiers[i] >= 3) {
                break;
            } else if (tiers[j] > 1) {
                tiers[i]++;
                tiers[j]--;

                var itemid = getRandomScrollFromTiers(tiers);
                if (itemid != -1) {
                    return itemid;
                }
            }
        }
    }

    return -1;
}

function getRandomScroll(tiers) {
    var itemid = getRandomScrollFromTiers(tiers);
    if (itemid == -1) {
        // worst case shift-right permutations...
        itemid = getRandomScrollFromRightPermutations(tiers);
    }

    return itemid;
}

function performExchange(sgItemid, sgCount) {
    if (cm.getMeso() < sgAppliedMeso) {
        return false;
    }

    for (var i = 0; i < sgItems.length; i++) {
        var itemid = sgItems[i];
        var count = sgAppliedItems[i];
        if (count > 0 && !cm.haveItem(itemid, count)) {
            return false;
        }
    }

    cm.gainMeso(-sgAppliedMeso);

    for (var i = 0; i < sgItems.length; i++) {
        var itemid = sgItems[i];
        var count = sgAppliedItems[i];
        cm.gainItem(itemid, -count);
    }

    cm.gainItem(sgItemid, sgCount);
    return true;
}

function generateRandomScroll() {
    importPackage(Packages.client.inventory);
    if (cm.getPlayer().getInventory(InventoryType.USE).getNumFreeSlot() >= 1) {
        var itemid = getRandomScroll(calculateScrollTiers());
        if (itemid != -1) {
            if (performExchange(itemid, 1)) {
                cm.sendNext("交易成功！你获得了 #r#t" + itemid + "##k。");
            } else {
                cm.sendOk("哦，看起来有些物品不见了……兑换前请仔细检查背包中提供的物品。");
            }
        } else {
            cm.sendOk("很抱歉给你带来不便，不过目前店里好像没有卷轴了……请稍后再试。");
        }
    } else {
        cm.sendOk("在尝试兑换卷轴前，请确保消耗栏有空位。");
    }
}
