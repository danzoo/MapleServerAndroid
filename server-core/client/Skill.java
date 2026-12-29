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

import constants.skills.SharedSkillIds;
import server.StatEffect;
import server.life.Element;

import java.util.ArrayList;
import java.util.List;

public class Skill {
    private final int id;
    private final List<StatEffect> effects = new ArrayList<>();
    private Element element;
    private int animationTime;
    private final int job;
    private boolean action;
    private int requiredWeapon;
    private int extraWeapon;

    public Skill(int id) {
        this.id = id;
        // Migrated shared skills carry a 5-digit ID whose prefix is a job group,
        // not a job. Use the original job they came from so 4th-job rules (SP
        // master-level caps, packet flags) still apply to them.
        this.job = SharedSkillIds.isShared(id) ? SharedSkillIds.representativeJob(id) : id / 10000;
    }

    public int getId() {
        return id;
    }

    public StatEffect getEffect(int level) {
        return effects.get(level - 1);
    }

    public int getMaxLevel() {
        return effects.size();
    }

    public boolean isFourthJob() {
        // Shared skills keep only one representative job in `job` for book/SP rules,
        // but a migrated skill can belong to both a 3rd-job and a 4th-job branch
        // (e.g. 31006 comes from 320/322). The packet's masterlevel flag must follow
        // every original job, matching the client's shared table, or the stream
        // desynchronizes for every skill after it.
        if (SharedSkillIds.isShared(id)) {
            return SharedSkillIds.isFourthJob(id);
        }
        if (job == 2212) {
            return false;
        }
        if (id == 22170001 || id == 22171003 || id == 22171004 || id == 22181002 || id == 22181003) {
            return true;
        }
        return job % 10 == 2;
    }

    public void setElement(Element elem) {
        element = elem;
    }

    public Element getElement() {
        return element;
    }

    public int getAnimationTime() {
        return animationTime;
    }

    public void setAnimationTime(int time) {
        animationTime = time;
    }

    public void incAnimationTime(int time) {
        animationTime += time;
    }

    public boolean isBeginnerSkill() {
        return id % 10000000 < 10000;
    }

    public void setWeaponRequirement(int requiredWeapon, int extraWeapon) {
        this.requiredWeapon = requiredWeapon;
        this.extraWeapon = extraWeapon;
    }

    public boolean hasWeaponRequirement() {
        return requiredWeapon != 0;
    }

    public boolean isWeaponAllowed(int weaponCategory) {
        return requiredWeapon == 0 || weaponCategory == requiredWeapon || weaponCategory == extraWeapon;
    }

    public void setAction(boolean act) {
        action = act;
    }

    public boolean getAction() {
        return action;
    }

    public void addLevelEffect(StatEffect effect) {
        effects.add(effect);
    }
}