# Penalty Shootout

Desktop Java Swing game for the final project requirements.

## Controls

- Move the mouse to aim at the goal.
- `A` / `Left` and `D` / `Right` also move the aim.
- Click, `Space`, or `Enter` shoots the ball.
- `P` pauses the game.
- `N` starts a new game.
- `Esc` exits.

## Project Structure

- `GameConfig` keeps all configurable constants.
- `GameEngine` contains game logic, goalkeeper movement, shot result, score and state.
- `GamePanel` renders the game and runs the game loop in a separate thread with `Thread.sleep`.
- `Goalkeeper` and `ShotBall` describe game objects.
- `GameFrame` and `Main` launch the Swing GUI.

## Build And Run

The project includes a portable JDK in `tools`, so no system installation is required.

Double-click:

```text
run.bat
```

Or run from PowerShell:

```powershell
.\run.ps1
```

To compile without launching the window:

```powershell
.\build.ps1
```
