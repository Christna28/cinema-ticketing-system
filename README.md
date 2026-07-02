# Small Cinema Ticketing and Seat Locking System

This is a Java Swing Client-Server prototype for the SWE312 Distributed Systems project.

## What It Demonstrates

- Client-Server architecture with multiple GUI clients connecting to one server.
- Seat locking to prevent double booking.
- Synchronization and concurrency using server-side locks and thread pools.
- Booking request scheduling with priority and FCFS ordering.
- Replication through transaction logs and seat/order snapshots.
- Multi-seat selection with customer/payment summary in the cashier GUI.
- Manager dashboard with showtime status, order history, scheduling history, and replication status.
- Admin showtime creation for demo sessions.

## Build

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
```

## Open In NetBeans

This repository contains a NetBeans-compatible Ant freeform project.

1. Open Apache NetBeans.
2. Choose `File > Open Project`.
3. Select this folder: `D:\Distribute_System_Project`.
4. Right-click the project and choose:
   - `Build` to compile.
   - `Run` to open the client launcher.
   - `Run Server` from the project context menu to start the server.
   - `Smoke Test` after the server is running to test the locking workflow.

## Run

Start the server first:

```powershell
java -cp out cinema.server.ServerMain
```

Start the GUI launcher:

```powershell
java -cp out cinema.client.AppLauncher
```

Run the command-line smoke test:

```powershell
java -cp out cinema.client.SmokeTest localhost 5050
```

Default users:

| Username | Password | Role |
| --- | --- | --- |
| cashier1 | 123456 | CASHIER |
| cashier2 | 123456 | CASHIER |
| admin | admin123 | ADMIN |
| manager | manager123 | MANAGER |

## Suggested Demo Flow

1. Start the server.
2. Open two GUI launchers and log in as `cashier1` and `cashier2`.
3. Select the same showtime in both clients.
4. In client A, lock seat A1.
5. In client B, refresh the same showtime and try locking A1.
6. Confirm booking in client A and show that A1 becomes sold.
7. Log in as `manager` to show connected requests, orders, scheduling history, and replication paths.
8. Log in as `admin` to add a new showtime and show its generated seat map.

## Upload To GitHub

Create an empty GitHub repository first, then run these commands in this folder:

```powershell
git init
git add README.md build.xml nbproject docs src .gitignore
git commit -m "Initial cinema ticketing system"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/YOUR_REPOSITORY.git
git push -u origin main
```

After that, future updates can be synchronized with:

```powershell
git add README.md build.xml nbproject docs src .gitignore
git commit -m "Describe the update"
git push
```
