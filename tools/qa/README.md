# 鸟笼放置与鹦鹉外观回归测试

本目录是独立的 Fabric 客户端测试模组。正常构建的 Parapet JAR 不包含测试方块、测试类或截图逻辑。

## 运行

在仓库根目录使用 JDK 25 运行 `./gradlew -I tools/qa/test.gradle runClient`。Windows 下运行 `gradlew.bat -I tools/qa/test.gradle runClient`。测试使用独立的单人世界，通过客户端右击流程发送放置请求，在集成服务端和客户端分别检查结果。

只构建测试模组时，将上面的 `runClient` 改成 `cageTestJar`。输出为 `build/qa/parapet-test.jar`。在独立测试实例里使用时，同时加载 Parapet、Fabric API 和 Fabric Client Game Test API，给 JVM 加上 `-Dfabric.client.gametest=true -Dfabric.client.gametest.modid=parapet_test`。测试工具还原游戏设置时，若其他模组注册的按键不在初始快照中，保留该按键当前的值。此兼容处理只用于测试工具。

## 检查范围

| 场景 | 预期 |
| --- | --- |
| 五档空笼 × 四个朝向 | 笼体完整，客户端和服务端各显示扣除一个。北向另检查拆下最高一格后只掉落一个笼子。 |
| 五档携鸟笼 | 每座笼中都能找回原来的虎皮鹦鹉和挂铃。 |
| 掉落的种子、可替换的草 | 能放置豪华笼。 |
| 实体占位、方块挡住上层 | 保留手里的笼子，地面不留残余笼体。 |
| 测试地板移除底座、替换上层或打碎笼体 | 取消放置，保留原物品，不复制掉落物，不覆盖其他方块刚放下的金块。 |
| 携鸟笼中途撤销后重放 | 失败时不生成鸟。更换地板后再次使用同一笼，笼中恰好一只鸟，保留挂铃。 |

在日志中检查 33 行 `CAGE_CHECK` 都以 `ok=true` 结束。随后检查 `PARAPET_CLIENT_BIRDS 38` 和测试进程退出码。测试会在 `screenshots` 下保存笼体和鸟类分组截图。截图供人工查看，每个实体只展示一种配色。

`ReactiveFloor` 用来稳定复现同步方块更新导致的放置中断。它不代表某一款具体模组或某个服务器的保护实现。
