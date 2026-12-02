# Hotdog Wheels 🌭🤖 — FTC BioBuzz Season

Welcome to the official robot code repository for **Hotdog Wheels** competing in the **FTC BioBuzz Season**. This codebase utilizes a modern **Command-Based Architecture** with **Pedro Pathing** motion profiling, optical odometry localization, and precision Vision/AprilTag tracking.

---

## 📌 Project Overview

This codebase is structured around clean abstraction layers separating **Hardware Subsystems**, **Reusable Commands**, and **Competition OpModes**:

* **Drive & Motion Profiling:** Mecanum / X-Drive control integrated with **Pedro Pathing** for smooth Bezier trajectory execution.
* **Localization:** SparkFun OTOS (Optical Tracking Odometry Sensor) integrated with Limelight 3A vision sensor feedback.
* **Shooter Mechanism:** Flywheel shooter subsystem featuring dynamic setpoint speed adjustments (`DPAD_UP` / `DPAD_DOWN`) and servo-assisted feeding.
* **Intake Mechanism:** High-speed intake subsystem for rapid game element capture and ejection.

---

## 🎮 Controller Keybinds (TeleOp)

| Input Button | Action / Mechanism |
| :--- | :--- |
| **Left Joystick** | Driving & Strafing (Field-Centric / Robot-Centric) |
| **Right Joystick** | Turning / Yaw Control |
| **Left Bumper** | Precision Slow-Speed Mode (50% power) |
| **DPAD UP** | Increase Shooter Flywheel Speed (+0.05 step) |
| **DPAD DOWN** | Decrease Shooter Flywheel Speed (-0.05 step) |
| **Button A** | Feed & Launch Ball (Hold to Shoot) |
| **Left Trigger** | Run Intake (Continuous) |
| **Button X** | Spit / Reverse Intake |

---

## 📁 Repository Structure

```
TeamCode/src/main/java/org/firstinspires/ftc/teamcode/
├── Commands/              # Command-based action logic
│   ├── ChassisCommands/   # Field-centric drive and AprilTag lock-on commands
│   ├── IntakeCommands/    # Intake and spit commands
│   └── ShooterCommands/   # Flywheel feed, speed-step, and default commands
├── Subsystems/            # Hardware abstraction layers
│   ├── ChassisSubsystem.java
│   ├── IntakeSubsystem.java
│   ├── LimeLightSubsystem.java
│   └── ShooterSubsystem.java
├── pedroPathing/          # Pedro Pathing configuration & autonomous paths
│   ├── Constants.java     # Motor directions, OTOS offsets, PIDF tuning
│   └── Paths.java         # Autonomous Bezier path definitions
├── CompCode/              # Competition TeleOp OpModes
│   └── Teleop.java        # Blue Alliance CommandOpMode
├── Testing/               # Calibration and test OpModes
│   ├── TeleopTest.java    # Standalone LinearOpMode driver test
│   └── LimelightTest.java # AprilTag vision feedback test
└── RobotConstants.java    # Hardware mapping strings & tuning constants
```

---

## 📜 Code Sharing & Open-Source Policy

Other FTC teams are welcome and encouraged to reference, study, or use any portion of this codebase for their own robots! 

If you use or adapt our code, subsystems, or autonomous logic in your project, we kindly ask that you give credit to **Hotdog Wheels** in your repository's `README.md` or engineering notebook. Happy building! 🌭🤖

---

## 🛠️ Credits & Open-Source Libraries

Special thanks to the FTC open-source community for providing high-quality tools and libraries that power this robot:

* 🤖 **[FTC Robot Controller SDK](https://github.com/FIRST-Tech-Challenge/FtcRobotController)** (`v12.0.0`) by **FIRST Tech Challenge**
  * Official FTC Android SDK supporting Control Hub, Driver Station, and hardware interfaces.

* 🚀 **[Pedro Pathing](https://pedropathing.com)** (`v1.0.3`) by **Baron Henderson & Team 20077 The Indubitables**
  * Advanced motion profiling, localizer integration, and Bezier curve path-following library.

* 🛠️ **[SolversLib](https://github.com/SeattleSolvers/SolversLib)** (`v0.3.4`) by **Team 18367 Seattle Solvers**
  * Lightweight Command-Based framework, Gamepad wrappers, PID controllers, and hardware utilities.

* 📊 **Panels Telemetry & Field** (`v1.1.0`) by **ByLazar**
  * High-performance telemetry management, field visualization, and configurable panels.

* 🎯 **[FTC Dashboard](https://github.com/acmerobotics/ftc-dashboard)** by **Acmerobotics**
  * Live telemetry graphs, camera video streaming, and real-time field rendering.

* 📍 **[SparkFun OTOS Driver](https://www.sparkfun.com)** by **SparkFun Electronics & FIRST**
  * Hardware driver for the SparkFun Optical Tracking Odometry Sensor.

* 📷 **[Limelight Vision SDK](https://limelightvision.io)** by **Limelight Vision**
  * Hardware and software SDK for high-speed AprilTag localization and target tracking.

---

## ⚙️ Building & Installation

1. Open Android Studio Narwhal (3 Feature Drop) or newer.
2. Select **File $\rightarrow$ Open** and choose the `FtcRobotController-hotdog-wheels` directory.
3. Perform a **Gradle Sync** (`Sync Project with Gradle Files` elephant icon).
4. Connect Driver Station or Control Hub via Wi-Fi Direct / USB and click **Run 'TeamCode'** (`Shift + F10`).
