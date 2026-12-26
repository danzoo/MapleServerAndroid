/*
	This file is part of the OdinMS Maple Story Server
    Copyright (C) 2008 Patrick Huy <patrick.huy@frz.cc>
		       Matthias Butz <matze@odinms.de>
		       Jan Christian Meyer <vimes@odinms.de>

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
package client;

public enum SkinColor {
    // 每个有 000020xx.img / 000120xx.img 素材的肤色（官服没有 14、17、31）。
    NORMAL(0),
    DARK(1),
    BLACK(2),
    PALE(3),
    BLUE(4),
    GREEN(5),
    PEARL_GOLD(6),
    PEARL_SILVER(7),
    PEARL_BRONZE(8),
    WHITE(9),
    PINK(10),
    RED(11),
    ELF(12),
    DEMON(13),
    SOFT_PETAL(15),
    FLUSHED_PETAL(16),
    CRYSTAL_LAVENDER(18),
    FLUSHED_LAVENDER(19),
    BLACK_DENIM(20),
    PINK_DENIM(21),
    BROWN_DENIM(22),
    BEIGE_DENIM(23),
    JADE_PEARL(24),
    GOLD_PEARL(25),
    SILVER_PEARL(26),
    BRONZE_PEARL(27),
    SPINEL(28),
    AMETHYST(29),
    HEALTHY(30),
    APATITE(32),
    APRICOT(33),
    SUMMER(34),
    MONSTER_PINK_BEAN(35),
    MONSTER_YETI(36),
    MONSTER_SLIME(37),
    MONSTER_MUSHROOM(38),
    MONSTER_STONE_GOLEM(39),
    MONSTER_PEPE(40),
    MO_XUAN(41),
    CUSTOM_FRESH_LAVENDER(42),
    CUSTOM_BLUSH_LAVENDER(43),
    CUSTOM_BLUSH_PEACH(44),
    CUSTOM_BLUE_PANDA(45),
    CUSTOM_CALICO_CAT(46),
    CUSTOM_CANDY_PURPLE(47),
    ORANGE_CRYSTAL(48),
    UNIQUE_ZOMBIE(49),
    DAWN_MOON(50),
    MYSTIC(51);

    final int id;

    SkinColor(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public static SkinColor getById(int id) {
        for (SkinColor l : SkinColor.values()) {
            if (l.getId() == id) {
                return l;
            }
        }
        return null;
    }
}
