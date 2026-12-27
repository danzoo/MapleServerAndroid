#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""删除 cosmic 数据库里指定账户及其全部关联数据。

用法:
    python delete_account.py <cosmic文件> <账户id> [<账户id> ...] [--dry-run]

示例:
    python delete_account.py ..\\desktop\\data\\databases\\cosmic 2
    python delete_account.py ..\\desktop\\data\\databases\\cosmic 2 4 5 --dry-run

会一并删除该账户下的角色及角色的背包物品、装备、技能、任务、键位、仓库、
邮件/拍卖行等关联表数据。删除在单个事务中完成，中途失败整体回滚。
建议执行前先备份 cosmic 文件；服务端运行中也可执行（SQLite WAL）。
"""
import argparse
import os
import sqlite3

# 按角色 id 清理的表 -> 可能使用的字段
CHAR_ID_TABLES = {
    "area_info": ["charid"],
    "bosslog_daily": ["characterid"],
    "bosslog_weekly": ["characterid"],
    "canonical_skill_originals": ["characterid"],
    "characterexplogs": ["charid"],
    "cooldowns": ["charid"],
    "eventstats": ["characterid"],
    "family_entitlement": ["charid"],
    "fredstorage": ["cid"],
    "keymap": ["characterid"],
    "medalmaps": ["characterid"],
    "monsterbook": ["charid"],
    "namechanges": ["characterid"],
    "playerdiseases": ["charid"],
    "playerbuffs": ["charid"],
    "questprogress": ["characterid"],
    "queststatus": ["characterid"],
    "savedlocations": ["characterid"],
    "skillmacros": ["characterid"],
    "skills": ["characterid"],
    "trocklocations": ["characterid"],
    "wishlists": ["charid"],
    "worldtransfers": ["characterid"],
    "buddies": ["characterid", "buddyid"],
    "famelog": ["characterid", "characterid_to"],
    "family_character": ["cid", "seniorid"],
    "marriages": ["husbandid", "wifeid"],
    "rings": ["partnerChrId"],
    "mts_cart": ["cid"],
    "bbs_replies": ["postercid"],
    "bbs_threads": ["postercid"],
    "newyear": ["senderid", "receiverid"],
    "reports": ["reporterid", "victimid"],
    "inventoryitems": ["characterid"],
    "inventorymerchant": ["characterid"],
    "dueypackages": ["ReceiverId"],
    "server_queue": ["characterid"],
    "gifts": ["to", "recipient"],
}

# 按账户 id 清理的表 -> 可能使用的字段
ACCOUNT_ID_TABLES = {
    "characters": ["accountid"],
    "storages": ["accountid"],
    "hwidaccounts": ["accountid"],
    "quickslotkeymapped": ["accountid"],
    "server_queue": ["accountid"],
    "ipbans": ["aid"],
    "macbans": ["aid"],
    "nxcode": ["retriever"],
    "mts_items": ["owner", "seller"],
}


def qi(identifier):
    return '"' + str(identifier).replace('"', '""') + '"'


def table_exists(conn, table):
    return (
        conn.execute(
            "SELECT 1 FROM sqlite_master WHERE type='table' AND name=?", (table,)
        ).fetchone()
        is not None
    )


def table_columns(conn, table):
    return {r[1] for r in conn.execute(f"PRAGMA table_info({qi(table)})").fetchall()}


class Deleter:
    def __init__(self, conn):
        self.conn = conn
        self.counts = {}

    def _record(self, table, count):
        if count > 0:
            self.counts[table] = self.counts.get(table, 0) + count

    def delete_in(self, table, columns, values):
        """按一组 id/名称清理表，只使用表里实际存在的字段。"""
        if not table_exists(self.conn, table) or not values:
            return 0
        existing = table_columns(self.conn, table)
        cols = [c for c in columns if c in existing]
        if not cols:
            return 0
        where = " OR ".join(
            f"{qi(c)} IN ({','.join('?' * len(values))})" for c in cols
        )
        cur = self.conn.execute(
            f"DELETE FROM {qi(table)} WHERE {where}", list(values) * len(cols)
        )
        self._record(table, cur.rowcount)
        return cur.rowcount

    def delete_where_in(self, table, column, subquery, params):
        """DELETE FROM table WHERE column IN (subquery)"""
        if not table_exists(self.conn, table) or column not in table_columns(
            self.conn, table
        ):
            return 0
        cur = self.conn.execute(
            f"DELETE FROM {qi(table)} WHERE {qi(column)} IN ({subquery})", params
        )
        self._record(table, cur.rowcount)
        return cur.rowcount


def delete_accounts(db_path, account_ids, dry_run=False):
    if not os.path.isfile(db_path):
        raise SystemExit(f"数据库文件不存在: {db_path}")

    conn = sqlite3.connect(db_path, timeout=15)
    conn.execute("PRAGMA busy_timeout=15000")
    try:
        if not table_exists(conn, "accounts"):
            raise SystemExit(f"不是有效的 cosmic 数据库（缺少 accounts 表）: {db_path}")
        if "id" not in table_columns(conn, "accounts"):
            raise SystemExit("accounts 表缺少 id 字段")

        ids = sorted({int(i) for i in account_ids})
        ph = ",".join("?" * len(ids))
        found = [
            r[0]
            for r in conn.execute(f"SELECT id FROM accounts WHERE id IN ({ph})", ids)
        ]
        missing = [i for i in ids if i not in found]
        if missing:
            print(f"[跳过] 账户不存在: {', '.join(map(str, missing))}")
        if not found:
            raise SystemExit("没有可删除的账户")

        acc_names = []
        for acc_id in found:
            name = conn.execute(
                "SELECT name FROM accounts WHERE id=?", (acc_id,)
            ).fetchone()[0]
            acc_names.append(name)
            print(f"账户: id={acc_id} name={name}")

        conn.execute("BEGIN IMMEDIATE")
        d = Deleter(conn)

        a_ph = ",".join("?" * len(found))
        char_rows = conn.execute(
            f"SELECT id, name FROM characters WHERE accountid IN ({a_ph})", found
        ).fetchall()
        char_ids = [r[0] for r in char_rows]
        char_names = [r[1] for r in char_rows if r[1]]
        if char_rows:
            print(
                "角色: "
                + ", ".join(f"id={r[0]} name={r[1]}" for r in char_rows)
            )

        if char_ids:
            ch_ph = ",".join("?" * len(char_ids))
            rows = conn.execute(
                f"SELECT inventoryitemid, petid FROM inventoryitems "
                f"WHERE characterid IN ({ch_ph})",
                char_ids,
            ).fetchall()
            item_ids = [r[0] for r in rows]
            pet_ids = [r[1] for r in rows if r[1] is not None and r[1] > 0]

            if item_ids:
                it_ph = ",".join("?" * len(item_ids))
                ring_ids = [
                    r[0]
                    for r in conn.execute(
                        f"SELECT ringid FROM inventoryequipment "
                        f"WHERE inventoryitemid IN ({it_ph})",
                        item_ids,
                    ).fetchall()
                    if r[0] is not None and r[0] > 0
                ]
                if ring_ids:
                    d.delete_in("rings", ["id"], ring_ids)
                item_sub = (
                    f"SELECT inventoryitemid FROM inventoryitems "
                    f"WHERE characterid IN ({ch_ph})"
                )
                for table in ("inventoryequipment", "inventorymerchant", "dueyitems"):
                    d.delete_where_in(table, "inventoryitemid", item_sub, char_ids)

            if pet_ids:
                d.delete_in("petignores", ["petid"], pet_ids)
                d.delete_in("pets", ["petid"], pet_ids)

            # 寄送/送礼记录的 ReceiverId 是角色 id
            d.delete_where_in(
                "dueyitems",
                "PackageId",
                f"SELECT PackageId FROM dueypackages WHERE ReceiverId IN ({ch_ph})",
                char_ids,
            )

            for table, cols in CHAR_ID_TABLES.items():
                d.delete_in(table, cols, char_ids)

        # 账户级关联表
        for table, cols in ACCOUNT_ID_TABLES.items():
            d.delete_in(table, cols, found)

        # 按角色名/账户名保存的记录（邮件 from/to、礼物 from、寄件人、拍卖行 owner）
        names = list(dict.fromkeys(char_names + acc_names))
        d.delete_in("notes", ["to", "from"], names)
        d.delete_in("gifts", ["from"], names)
        duey_cols = table_columns(conn, "dueypackages") if table_exists(conn, "dueypackages") else set()
        if "SenderName" in duey_cols:
            d.delete_in("dueypackages", ["SenderName"], names)
        d.delete_in("mts_items", ["sellername"], names)

        if char_ids:
            d.delete_in("characters", ["id"], char_ids)
        d.delete_in("accounts", ["id"], found)

        if dry_run:
            conn.rollback()
            print("模式: --dry-run（未写入数据库）")
        else:
            conn.commit()
            print("已提交删除事务")

        print("删除统计:")
        if d.counts:
            for table in sorted(d.counts):
                print(f"  {table}: {d.counts[table]}")
        else:
            print("  (无匹配数据)")
    except Exception:
        conn.rollback()
        raise
    finally:
        conn.close()


def main(argv=None):
    parser = argparse.ArgumentParser(
        description="删除 cosmic 数据库中指定账户 id 及其全部关联数据"
    )
    parser.add_argument("db", help="cosmic 数据库文件路径")
    parser.add_argument("account_ids", nargs="+", type=int, help="要删除的账户 id，可多个")
    parser.add_argument("--dry-run", action="store_true", help="只统计受影响行数，不实际删除")
    args = parser.parse_args(argv)
    delete_accounts(args.db, args.account_ids, dry_run=args.dry_run)


if __name__ == "__main__":
    main()
