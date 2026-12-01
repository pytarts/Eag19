# Eaglercraft 1.19.4 (opensource)

A java project bringing minecraft 1.19.4 to the web via teaVM an AOT compiler used to compile java bytecode to wasm

## About the project

Development begun in late 2025 and it was an uhh... rough road very annoying things,errors and bugs alot of other stuff stopped/discouraged me but somehow singleplayer worked! it was one of the happiest moments of my life. Welp let's take a look at the project structure

## Project structure

```
 Root
   |
   |
   |---desktopRuntime(assets dir and desktop debug dir)
   |
   |---gradle(gradle wrapper)
   |
   |---jdk-shims(shims used for internal jdk mechanics)
   |
   |
   |---patcher(incomplete patcher)
   |
   |
   |---src(main sourcecode)
   |
   |---target_*(3 build projects)
   |
   |---teavm-patches (patches done to the compiler teavm)
```

## Progress
- Singleplayer does infact work 
- The Eagler handshake has been verified against `wss://arch.mc` (server protocol 5, game protocol 762); full in-client login and gameplay are not verified
- Skins work
- Capes do not work
- Fast tho 👀

## Eag19 Nova
Eag19 Nova is an original in-client ClickGUI, accessible from the title and pause menus. It currently has 24 built-in modules: Keystrokes, FPS, Coordinates, World Time, Direction, Speed, Armor Durability, Day Counter, Health, Food Status, Experience, Held Item, Held Durability, Effect Timers, Ping, Compact Viewmodel, Auto Respawn, a local Totem Counter, Bundle Peek, Shulker Peek, Chat Timestamps, Low Fire, Durability Tooltip, and FPS Optimizer. The optimizer can reduce selected graphics settings and restores the captured settings when disabled. Module states are saved in `options.txt`, and the module cards can be scrolled. The GUI also groups existing video, performance, controls, visual, chat, and audio settings. These are native client modules, not a loader for arbitrary Fabric or Forge JARs. The server handshake was tested, but in-client login and gameplay are not verified; WispCraft is not integrated.

## Support minecraft
Even though this project is practically ccracking minecraft via stubbing out it's authorization services YOU should support it devs at mojang spend hours of their own life into these codebases like i myself was BLOWN AWAY the first time i saw the mass of the minecraft codebase. I hope you understand the suffering of mojang buy minecraft if you can please 💖

## About ai usage in the project

Ai. I think most of yall have heard of ai it really is a great thing to use here ik the things you can be scared of can be for example 
ram prices
CPU prices
etc.

All i wanna say is that Ai is fine only if it's disclosed i hope you can understand that ai was mostly used in the making of Eag19 (if you guys still wouldn't care about what i said go to norshares port i think it's human) Here's the link [norshare-eag19](https://norshare.net)

Thank you for taking your time to read the readme see ya!
