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
/* Delli
	Looking for Delli 3 (925010200)
	Hypnotize skill quest NPC.
 */

var status;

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
            if (cm.getMapId() != 925010400) {
                em = cm.getEventManager("DelliBattle");
                if (em == null) {
                    cm.sendOk("德利战斗出现了错误。");
                    cm.dispose();
                    return;
                } else if (cm.isUsingOldPqNpcStyle()) {
                    action(1, 0, 0);
                    return;
                }

                cm.sendSimple("#e#b<组队任务：拯救德利>\r\n#k#n" + em.getProperty("party") + "\r\n\r\n#r#p1095000##k派你来的？她担心我吗？……听到这个真让我过意不去，可我现在还不能回去，有些怪物正受着黑魔法师的影响，我必须解救它们！……看来你也不会就这么接受吧？你愿意和队员们一起帮我吗？愿意的话，请让你的#b队长#k来和我谈谈。#b\r\n#L0#我想要执行组队任务。\r\n#L1#我想要 " + (cm.getPlayer().isRecvPartySearchInviteEnabled() ? "关闭" : "开启") + " 组队搜索。\r\n#L2#我想要听取更多相关细节。");
            } else {
                cm.sendYesNo("任务成功了，感谢你的护送！我可以把你带到#b#m120000104##k，准备好了吗？");
            }
        } else if (status == 1) {
            if (cm.getMapId() != 925010400) {
                if (selection == 0) {
                    if (cm.getParty() == null) {
                        cm.sendOk("处于组队状态时，才能执行组队任务。");
                        cm.dispose();
                    } else if (!cm.isLeader()) {
                        cm.sendOk("如果想执行组队任务，请让你的队长来和我对话。");
                        cm.dispose();
                    } else {
                        var eli = em.getEligibleParty(cm.getParty());
                        if (eli.size() > 0) {
                            if (!em.startInstance(cm.getParty(), cm.getPlayer().getMap(), 1)) {
                                cm.sendOk("本频道已经有队伍正在执行组队任务，请等待其完成组队任务或切换至其他频道。");
                            }
                        } else {
                            cm.sendOk("目前无法执行组队任务，原因可能是组队人数不满足要求，组队中存在不符合资格的成员，组队成员没有进入本地图之一。如果缺少组队成员，请尝试组队搜索功能。");
                        }

                        cm.dispose();
                    }
                } else if (selection == 1) {
                    var psState = cm.getPlayer().toggleRecvPartySearchInvite();
                    cm.sendOk("现在组队搜索状态为: #b" + (psState ? "已开启" : "已关闭") + "#k。需要更改时请与我对话。");
                    cm.dispose();
                } else {
                    cm.sendOk("#e#b<组队任务：拯救德利>#k#n\r\n 一场伏击正在逼近！我必须在这片区域站上大约6分钟才能完成解放，请在这段时间保护我，直到任务完成。");
                    cm.dispose();
                }
            } else {
                cm.warp(120000104);
                cm.dispose();
            }
        }
    }
}