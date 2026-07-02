# SWE312 作业要求摘要

本次作业要求小组设计并实现一个 small business Client-Server System，并且必须有 proper graphical user interface。老师特别强调要体现 Distributed Systems 中的 locking、synchronization and concurrency、scheduling、replication。

我们选定的题目是“小型电影院售票与座位锁定 Client-Server 系统”。这个题目适合评分要求，因为电影院座位是天然共享资源，多个售票客户端可能同时抢同一个座位，因此可以清楚展示锁、并发控制和状态同步。

## 需要完成什么

- 一个可运行的 Java GUI Client-Server 系统。
- 多个客户端可以同时连接服务器。
- 客户端可以登录、查看电影场次、查看座位图、锁定座位、确认购票。
- 服务器必须防止同一座位被两个客户端重复售卖。
- 系统需要展示请求调度，例如 VIP 请求优先、同优先级按先到先服务。
- 系统需要展示复制机制，例如交易日志、座位快照、订单快照或恢复记录。
- 报告需要包含 Introduction、Background、Design Features、Limitations、Conclusion、References、Code 和 Output screenshots。

## 对应评分点

- Design: Client-Server 架构、GUI 页面导航、电影/场次/座位/订单组合。
- Creativity: 并发抢座、座位锁定、请求调度、复制日志。
- Objects: User、Movie、Showtime、Seat、SeatLock、BookingRequest、TicketOrder 等对象。
- Methods: login、loadSeatMap、requestSeatLock、confirmBooking、scheduleRequest、replicateTransaction 等方法。
- Complexity: 多客户端并发、锁超时释放、队列排序、状态复制与恢复。
- Presentation: 现场打开两个客户端抢同一座位，并展示服务器监控和复制日志。
- Document: 按老师要求格式完成报告，加入截图、核心代码和引用。

