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
/* Ronan
	Hidden Street - Developers' Headquarters (777777777)
	HeavenMS developer info.
 */

var status;

var ambientSong = "Bgm04/Shinin'Harbor";

var feature_tree = [];
var feature_cursor;

var tabs = ["PQs", "Skills", "Quests", "Player Social Network", "Cash & Items", "Monsters, Maps & Reactors", "PQ potentials", "Player potentials", "Server potentials", "Commands", "Custom NPCs", "Localhost edits", "Project"];
var tabNames = ["组队任务", "技能", "任务", "玩家社交网络", "现金与道具", "怪物、地图与反应器", "组队任务扩展", "玩家扩展", "服务器扩展", "指令", "自定义NPC", "本地修改", "项目"];

function addFeature(feature) {
    feature_cursor.push(feature);
}

function writeFeatureTab_PQs() {
    addFeature("HPQ/KPQ/LPQ/LMPQ/OPQ/APQ/EllinPQ/PiratePQ 等组队任务。");
    addFeature("RnJPQ、HorntailPQ、TreasurePQ、ElnathPQ、HolidayPQ。");
    addFeature("CWKPQ 已改为远征队式副本。");
    addFeature("心疤狮王、暗黑龙王、昭和、蝙蝠怪、扎昆、品克缤。");
    addFeature("远征队支持入场次数限制系统。");
    addFeature("公会组队任务及多大厅排队系统可用。");
    addFeature("全新组队任务：BossRushPQ、CafePQ。");
    addFeature("武陵道场。");
    addFeature("怪物嘉年华 1 和 2——感谢 Dragohe4rt 和 Jayd！");
    addFeature("阿里安特组队任务——感谢 Dragohe4rt 和 Jayd！");
    addFeature("拉塔尼卡船长组队讨伐首领。");
    addFeature("补齐了事件脚本缺失的必需方法。");
    addFeature("确保活动大厅名称实例的唯一性。");
}

function writeFeatureTab_Skills() {
    addFeature("审查并修复了许多技能，例如偷取和时空门。");
    addFeature("治疗术更接近 GMS：修复了 HP 回复与技能封包。");
    addFeature("改进战舰：HP 可见，且切换地图后保持。");
    addFeature("制作技能功能完善——封包感谢 Arnah。");
    addFeature("椅子精通——地图椅子可提升 HP/MP 恢复速度。");
    addFeature("武陵道场技能可用。");
    addFeature("怪物磁铁对首领使用不再崩溃。");
    addFeature("怪物磁铁对定身目标使用不再崩溃——感谢 shavit！");
    addFeature("技能消耗 HP/MP 会触发宠物自动吃药。");
    addFeature("其他玩家也能看到元素武器附魔效果。");
}

function writeFeatureTab_Quests() {
    addFeature("玩具城玩偶屋任务可用。");
    addFeature("启动任务所需任务道具能正确显示。");
    addFeature("任务现在能正确发放奖励道具。");
    addFeature("任务起始道具在再次与 NPC 对话时可重新领取。");
    addFeature("奖励选择功能正常。");
    addFeature("修复了大量任务。");
    addFeature("战神任务线已审查。");
    addFeature("审查了多个四转技能任务线。");
    addFeature("奖励系统现在会查找道具堆叠。");
    addFeature("三转考官题库包含全部 40 道题。");
    addFeature("道具强化功能可用。");
    addFeature("修复了 NPC 对话时玩家移动的问题。");
    addFeature("审查了将任务进度数据用作条件的情况。");
}

function writeFeatureTab_PlayerSocialNetwork() {
    addFeature("组队搜索完全可用。");
    addFeature("公会与联盟系统完全可用。");
    addFeature("公会合约系统置于公会总部。");
    addFeature("仅限新手参加的组队。");
    addFeature("队员血条会计算装备带来的 HP 增益。");
    addFeature("全面审查了个人商店与雇佣商人。");
    addFeature("商人交易会立即通知店主。");
    addFeature("玩家交易时正确检查金币与背包空间。");
    addFeature("游戏小房间的密码系统可用。");
    addFeature("非本人道具的拾取冷却时间正确。");
    addFeature("改进排名系统，每日更新名次。");
    addFeature("保护并改进了表情系统。");
    addFeature("自动支持玩家 NPC 与名人堂。");
    addFeature("订婚与结婚系统带戒指特效。");
    addFeature("结婚愿望单——感谢 Dragohe4rt！");
    addFeature("装备会向所有人显示等级与经验信息。");
    addFeature("进一步改进现有小游戏机制。");
    addFeature("交易通过握手同步完成。");
    addFeature("交易后显示类似 GMS 的交易结果。");
}

function writeFeatureTab_CashItems() {
    addFeature("经验/掉落/外观优惠券。");
    addFeature("经验/掉落优惠券在有效期内作为增益效果生效。");
    addFeature("大量现金道具可用。");
    addFeature("可用现金道具被使用后会正确消耗所点格。");
    addFeature("卡密优惠券可用，支持多种道具。");
    addFeature("统一了宠物、戒指和现金道具的唯一 ID。");
    addFeature("MapleTV 机制已稳定，并按世界分离。");
    addFeature("类似 GMS 的五子棋/记忆卡掉落概率。");
    addFeature("新回城卷轴：抗驱逐，可抵消首领驱逐。");
    addFeature("背包系统会检查空位与堆叠空间。");
    addFeature("仓库的“整理道具”功能可用。");
    addFeature("道具近距离评估模式。");
    addFeature("审查了宿命剪刃与不可交易道具。");
    addFeature("修复了现金背包中宠物的位置问题。");
    addFeature("审查了时装相关内容，基本与 GMS 一致。");
    addFeature("整形师/造型师不再卡住角色。");
    addFeature("重做扭蛋掉落，效果接近官网列表。");
    addFeature("鞋子防滑卷轴。");
    addFeature("御寒卷轴。");
    addFeature("维加的咒语。");
    addFeature("密涅瓦的猫头鹰。");
    addFeature("宠物无视道具。");
    addFeature("新年贺卡。");
    addFeature("风筝。");
    addFeature("现金商城惊喜。");
    addFeature("枫叶人生。");
    addFeature("经验加成。");
}

function writeFeatureTab_MonstersMapsReactors() {
    addFeature("现在所有怪物图鉴卡片都可掉落。");
    addFeature("为许多缺失怪物补充了金币掉落数据。");
    addFeature("怪物图鉴显示更新后的掉落信息。");
    addFeature("所有技能书/专精书现在都可获得。");
    addFeature("增强仇恨系统，支持实时 DPS 检测。");
    addFeature("新仇恨机制下，傀儡能使目标怪物留在附近。");
    addFeature("怪物现在可以掉落多件相同装备。");
    addFeature("怪物只掉落玩家/队伍可拾取的道具。");
    addFeature("怪物不再那么容易从平台边缘掉落。");
    addFeature("非技能怪物移动会正确消耗 MP。");
    addFeature("限制小怪召唤数量。");
    addFeature("实现怪物接触与技能位移驱逐。");
    addFeature("重新设计暗黑龙王机制：组装与承受伤害。");
    addFeature("实现僵尸化异常状态。");
    addFeature("伤害反射怪物技能图标不再延迟显示。");
    addFeature("为数十个首领添加首领血条。");
    addFeature("游戏会优先显示当前目标首领的血条。");
    addFeature("首领血条与服务器消息开关——GabrielSin 的点子。");
    addFeature("地图持续伤害与中和剂功能可用。");
    addFeature("道具会稳定保持在可走动区域内。");
    addFeature("船只、电梯及其他交通工具机制可用。");
    addFeature("绯红蝙蝠怪船只接近特效可用。");
    addFeature("带永恒道具的地图不再使道具过期。");
    addFeature("组队任务、出租车和活动会将玩家传送到随机出生点。");
    addFeature("发现脚本传送门缺失的传送门音效。");
    addFeature("组队任务箱子打开时会喷出道具，类似 GMS。");
    addFeature("反应堆会智能拾取场景中的道具。");
    addFeature("更新脚本传送门，现在带有正确的传送门音效。");
    addFeature("审查了 Masteria、世界之旅、沙漠之城与新叶城。");
    addFeature("为蘑菇城、世界之旅与艾琳区域添加世界地图。");
    addFeature("在世界地图中添加世界之旅与 Masteria 大陆。");
    addFeature("修复了世界地图提示与链接的多个问题。");
    addFeature("全球掉落按大陆分离。");
    addFeature("巨型蛋糕首领掉落雪袋子与枫叶道具。");
}

function writeFeatureTab_PQpotentials() {
    addFeature("高级且安全的组队任务报名系统。");
    addFeature("大厅系统：同一频道可存在多个组队任务实例。");
    addFeature("远征队系统：多支队伍可加入同一实例。");
    addFeature("公会队列：为公会组队任务提供公会报名。");
    addFeature("EIM 池系统：优化实例配置加载。");
    addFeature("召回系统：掉线后玩家可重新加入组队任务。");
}

function writeFeatureTab_Playerpotentials() {
    addFeature("冒险家坐骑任务可用。");
    addFeature("所有装备均可升级。");
    addFeature("玩家经验倍率。");
    addFeature("通过任务与活动实例获得人气度。");
    addFeature("宠物进化功能可用（非 GMS 样式）。");
    addFeature("审查了快捷键设置系统。");
    addFeature("角色栏位按世界/全服分配。");
    addFeature("可选按职业类别分离现金商城背包。");
    addFeature("玩家只能管理同类型邀请。");
    addFeature("玩家增益可带条件触发效果。");
    addFeature("猜拳小游戏——感谢 Arnah！");
}

function writeFeatureTab_Serverpotentials() {
    addFeature("多世界支持。");
    addFeature("每个世界从服务器启动起可拥有独立倍率。");
    addFeature("动态部署世界/频道。");
    addFeature("背包自动归集与自动整理功能。");
    addFeature("增强自动吃药：智能宠物喂药。");
    addFeature("增强增益系统：只保留最佳增益效果。");
    addFeature("增强 AP 自动分配：优先满足装备需求。");
    addFeature("增强背包检查：智能获取空位。");
    addFeature("增强宠物拾取处理：避免粗暴遍历背包。");
    addFeature("匹配系统：所有成员确认后才触发操作。");
    addFeature("玩家评选的猫头鹰与现金商城畅销榜。");
    addFeature("调整宠物/坐骑饥饿速度至平衡成长率。");
    addFeature("一致的经验与金币获取系统。");
    addFeature("弗雷德里克银行会警告并删除未领取道具。");
    addFeature("NPC 制作师不再随意收取道具。");
    addFeature("杜伊：收到包裹弹窗及多项投递机制。");
    addFeature("宠物拾取会优先考虑玩家攻击过的道具。");
    addFeature("频道容量条与带容量检查的世界。");
    addFeature("其他玩家可以看到异常状态，即使切换地图后也会保留。");
    addFeature("异常状态会持久保存，玩家登录后仍保留。");
    addFeature("其他玩家可以看到中毒伤害数值。");
    addFeature("怪物图鉴播报器会根据需求显示信息。");
    addFeature("自定义监狱系统。");
    addFeature("自定义钓鱼系统，带“季节性”上钩时间。");
    addFeature("实际钓鱼处理与渔网——感谢 Dragohe4rt！");
    addFeature("自定义地图租赁系统。");
    addFeature("删除角色功能。");
    addFeature("流畅的全角色查看，现在显示账号下所有角色。");
    addFeature("集中服务器时间，提升处理器性能。");
    addFeature("集中时间戳处理，不再使用接收时间戳。");
    addFeature("自动存档（定期将玩家数据保存到数据库）。");
    addFeature("支持固定及随机化 HP/MP 成长率。");
    addFeature("玩家的最大 HP/MP 计算会包含装备增益。");
    addFeature("防止“运行一段时间后 NPC 消失”的问题。");
    addFeature("10 级及以下新手可以分配 AP。");
    addFeature("超过阶段上限的 SP 在转职后恢复。");
    addFeature("已验证用户可跳过 PIN/PIC 系统。");
    addFeature("账号自动注册——感谢 shavit！");
    addFeature("所有 NPC 均可编写脚本——感谢 GabrielSin！");
}

function writeFeatureTab_Commands() {
    addFeature("召唤扎昆/暗黑龙王/品克缤。");
    addFeature("永久 NPC 与怪物。");
    addFeature("新增若干指令。");
    addFeature("排名指令可按世界或全服高亮用户。");
    addFeature("服务器指令按 GM 等级分层。");
    addFeature("重构指令文件布局——感谢 Arthur L！");
    addFeature("提升“搜索”性能并添加地图搜索。");
}

function writeFeatureTab_CustomNPCs() {
    addFeature("斯皮格曼：自动岩石精炼。");
    addFeature("Asia：卷轴与稀有道具商店 NPC。");
    addFeature("阿卜杜拉：列出所需技能书/专精书的掉落怪物。");
    addFeature("E 特工：饰品制作师。");
    addFeature("达莱尔：自动装备合成。");
    addFeature("捐赠箱：自动道具收购。");
    addFeature("Coco 与红心 A：制作 C 级卷轴。");
    addFeature("巴里（MapleTV）：填充图鉴并用道具兑换卷轴。");
}

function writeFeatureTab_Localhostedits() {
    addFeature("修复“NPC 对话中出现 n”的问题。");
    addFeature("移除魔法攻击、防御、命中与回避的上限。");
    addFeature("移除 MTS 屏蔽。");
    addFeature("移除 10 级以下新手的组队限制。");
    addFeature("大幅提高移动速度上限。");
    addFeature("移除新手的 AP 使用限制。");
    addFeature("移除制作技能制作非武器时禁用攻击宝石的限制。");
    addFeature("移除 AP 过量弹窗——感谢 kevintjuh93！");
    addFeature("移除“GM 不能攻击”限制——感谢 kevintjuh93！");
    addFeature("移除“升级了！”提示——感谢 PrinceReborn！");
}

function writeFeatureTab_Project() {
    addFeature("整理项目代码。");
    addFeature("大幅更新掉落数据。");
    addFeature("高可配置且优化的服务器。");
    addFeature("修复/补充了许多缺失的封包操作码。");
    addFeature("发现了源码中的大量操作码。");
    addFeature("审查了许多需要注意的 Java 实现。");
    addFeature("审查 SQL 数据，消除重复记录。");
    addFeature("改进登录阶段，使用缓存代替数据库查询。");
    addFeature("修复登录管理系统的多处漏洞。");
    addFeature("开发稳健的防漏洞登录协调器。");
    addFeature("修正已登录账号唯一性处理。");
    addFeature("使用 HikariCP 改进数据库连接调用。");
    addFeature("使用 Java 线程池改进可运行任务调用。");
    addFeature("开发多个内容分析调查工具。");
    addFeature("移除游戏文件中残留的无效道具名称。");
    addFeature("重构道具脚本，正确使用 NPC 对话。");
    addFeature("ThreadTracker：运行时死锁检测工具。");
    addFeature("频道、世界与全服定时器管理。");
    addFeature("将服务开发为抢占式任务调度器。");
    addFeature("全面审查玩家属性封装。");
    addFeature("大幅审查未来任务管理，减少线程创建并缓解 TimerManager 任务过载。");
}

function writeAllFeatures() {
    var re = /[ ,&\/]+/g;

    for (var i = 0; i < tabs.length; i++) {
        feature_cursor = [];

        var tabName = (tabs[i]).replace(re, "");
        this["writeFeatureTab_" + tabName]();

        feature_tree.push(feature_cursor);
    }
}

function start() {
    status = -1;
    writeAllFeatures();
    action(1, 0, 0);
}

function action(mode, type, selection) {
    importPackage(Packages.tools);
    if (mode == -1) {
        cm.getPlayer().sendPacket(PacketCreator.musicChange(ambientSong));
        cm.dispose();
    } else {
        if (mode == 0 && type > 0) {
            cm.getPlayer().sendPacket(PacketCreator.musicChange(ambientSong));
            cm.dispose();
            return;
        }
        if (mode == 1) {
            status++;
        } else {
            status--;
        }

        if (status == 0) {
            var sendStr = "HeavenMS 的开发历时四年，在 Solaxia 的基础上继续前行。我很高兴地说，开发过程中一直得到数十位贡献者和支持者的鼓励（真心感谢你们的信任，各位朋友！）。\r\n\r\n说说成果：诞生了许多很棒的功能，开发目标是找回当年的 GMS 体验。现在，这些缺失已久的功能都以本服务器的形式呈现在你面前。冒险岛万岁！！\r\n\r\n以下是 #bHeavenMS#k 的功能：\r\n\r\n";
            for (var i = 0; i < tabs.length; i++) {
                sendStr += "#L" + i + "##b" + tabNames[i] + "#k#l\r\n";
            }

            cm.sendSimple(sendStr);
        } else if (status == 1) {
            var tabName;

            for (var i = 0; i < tabs.length; i++) {
                if (selection == i) {
                    tabName = feature_tree[i];
                    break;
                }
            }

            var sendStr = "#b" + tabNames[selection] + "#k：\r\n\r\n";
            for (var i = 0; i < tabName.length; i++) {
                sendStr += "  #L" + i + "# " + tabName[i];
                sendStr += "#l\r\n";
            }

            cm.sendPrev(sendStr);
        } else {
            cm.getPlayer().sendPacket(PacketCreator.musicChange(ambientSong));
            cm.dispose();
        }
    }
}

function generateSelectionMenu(array) {
    var menu = "";
    for (var i = 0; i < array.length; i++) {
        menu += "#L" + i + "#" + array[i] + "#l\r\n";
    }
    return menu;
}