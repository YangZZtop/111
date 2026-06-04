#!/usr/bin/env python3
# 生成报告所需图：系统架构图、数据库 ER 图、借书时序图
from graphviz import Digraph

FONT = "WenQuanYi Zen Hei"
OUT = __file__.rsplit("/", 1)[0] + "/images"
import os
os.makedirs(OUT, exist_ok=True)


def architecture():
    g = Digraph("arch", format="png")
    g.attr(rankdir="TB", fontname=FONT, bgcolor="white", nodesep="0.4", ranksep="0.7")
    g.attr("node", fontname=FONT, fontsize="12", style="filled")
    g.attr("edge", fontname=FONT, fontsize="10")

    g.node("client", "客户端 / 浏览器\n(REST 调用)", shape="oval", fillcolor="#E8F0FE")
    g.node("gw", "API 网关 library-gateway:8080\n路由 / Sentinel 限流 / 熔断", shape="box", fillcolor="#FCE8B2")

    with g.subgraph(name="cluster_svc") as c:
        c.attr(label="微服务集群", fontname=FONT, color="#BBBBBB", style="dashed")
        c.node("user", "用户服务\nlibrary-user:8001", shape="box", fillcolor="#D9EAD3")
        c.node("book", "图书服务\nlibrary-book:8002\n(Seata RM)", shape="box", fillcolor="#D9EAD3")
        c.node("file", "文件服务\nlibrary-file:8003", shape="box", fillcolor="#D9EAD3")
        c.node("borrow", "借阅服务\nlibrary-borrow:8004\n(Seata TM)", shape="box", fillcolor="#D9EAD3")

    g.node("nacos", "Nacos\n注册中心 + 配置中心", shape="cylinder", fillcolor="#CFE2F3")
    g.node("seata", "Seata Server\n分布式事务协调", shape="cylinder", fillcolor="#CFE2F3")
    g.node("sw", "SkyWalking\n调用链追踪", shape="cylinder", fillcolor="#CFE2F3")
    g.node("minio", "MinIO\n分布式文件存储", shape="cylinder", fillcolor="#CFE2F3")
    g.node("mysql", "MySQL\n(library_user/book/borrow)", shape="cylinder", fillcolor="#F4CCCC")

    g.edge("client", "gw")
    for s in ["user", "book", "file", "borrow"]:
        g.edge("gw", s, label="lb://")
    g.edge("borrow", "book", label="OpenFeign\n(扣/还库存)", color="#CC0000")

    # 基础设施关联
    for s in ["gw", "user", "book", "file", "borrow"]:
        g.edge(s, "nacos", style="dashed", color="#3C78D8", arrowhead="none")
    g.edge("borrow", "seata", style="dashed", color="#6AA84F")
    g.edge("book", "seata", style="dashed", color="#6AA84F")
    for s in ["user", "book", "borrow"]:
        g.edge(s, "mysql", style="dashed", color="#A64D79", arrowhead="none")
    g.edge("file", "minio", style="dashed", color="#674EA7")
    for s in ["gw", "user", "book", "file", "borrow"]:
        g.edge(s, "sw", style="dotted", color="#999999", arrowhead="none")

    g.render(OUT + "/architecture", cleanup=True)
    print("architecture.png")


def er():
    g = Digraph("er", format="png")
    g.attr(rankdir="LR", fontname=FONT, bgcolor="white")
    g.attr("node", shape="plaintext", fontname=FONT, fontsize="11")

    def table(name, title, rows):
        head = f'<tr><td bgcolor="#4A86E8"><font color="white"><b>{title}</b></font></td></tr>'
        body = "".join(f"<tr><td align='left'>{r}</td></tr>" for r in rows)
        return f'<<table border="0" cellborder="1" cellspacing="0">{head}{body}</table>>'

    g.node("user", table("tb_user", "tb_user 用户表", [
        "PK id BIGINT", "username 用户名", "password 密码(MD5)",
        "role 角色 READER/ADMIN", "real_name 姓名", "phone / email"]))
    g.node("book", table("tb_book", "tb_book 图书表", [
        "PK id BIGINT", "isbn / title / author", "publisher / category",
        "price 定价", "stock 库存", "cover_url 封面", "status 状态"]))
    g.node("borrow", table("tb_borrow", "tb_borrow 借阅记录表", [
        "PK id BIGINT", "FK user_id 借阅人", "FK book_id 图书",
        "book_title 快照", "status BORROWED/RETURNED",
        "borrow_time / due_time / return_time"]))
    g.node("undo", table("undo_log", "undo_log (Seata AT)", [
        "xid 全局事务ID", "branch_id 分支ID",
        "rollback_info 回滚快照", "log_status / log_created"]))

    g.edge("borrow", "user", label="user_id", arrowhead="crow", fontname=FONT)
    g.edge("borrow", "book", label="book_id", arrowhead="crow", fontname=FONT)
    g.edge("book", "undo", style="dashed", label="同库", fontname=FONT)
    g.edge("borrow", "undo", style="dashed", label="同库", fontname=FONT)

    g.render(OUT + "/er", cleanup=True)
    print("er.png")


def sequence():
    # 用 dot 画借书的分布式事务时序（泳道近似）
    g = Digraph("seq", format="png")
    g.attr(rankdir="TB", fontname=FONT, bgcolor="white", ranksep="0.45")
    g.attr("node", fontname=FONT, fontsize="11", shape="box", style="filled", fillcolor="#F3F3F3")
    g.attr("edge", fontname=FONT, fontsize="10")

    steps = [
        ("s0", "客户端 POST /api/borrow {userId, bookId}"),
        ("s1", "网关路由到 借阅服务 (Sentinel 限流校验通过)"),
        ("s2", "借阅服务 @GlobalTransactional 开启全局事务 (Seata TM 申请 XID)"),
        ("s3", "校验是否重复借阅"),
        ("s4", "Feign 调用 图书服务 getById (XID 透传)"),
        ("s5", "本地插入 tb_borrow 记录 (写 undo_log)"),
        ("s6", "Feign 调用 图书服务 decreaseStock (Seata 分支事务, 写 undo_log)"),
        ("ok", "库存充足 → 各分支提交 → 全局提交 (删除 undo_log) → 返回成功"),
        ("ko", "库存不足/服务熔断 → 抛异常 → Seata 全局回滚\n(借阅记录 + 库存按 undo_log 还原)"),
    ]
    for k, v in steps:
        fill = "#D9EAD3" if k == "ok" else ("#F4CCCC" if k == "ko" else "#F3F3F3")
        g.node(k, v, fillcolor=fill)
    chain = ["s0", "s1", "s2", "s3", "s4", "s5", "s6"]
    for a, b in zip(chain, chain[1:]):
        g.edge(a, b)
    g.edge("s6", "ok", label="成功路径", color="#6AA84F")
    g.edge("s6", "ko", label="失败路径", color="#CC0000")
    g.render(OUT + "/sequence", cleanup=True)
    print("sequence.png")


if __name__ == "__main__":
    architecture()
    er()
    sequence()
