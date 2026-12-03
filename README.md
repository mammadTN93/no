# Ritual Spell Book (Fabric, Minecraft Java 1.21.1)
Not yet compiled or tested in game.

## Build the .jar (free, no coding)
1. Unzip this folder.
2. Make a free account at github.com and create a new repository.
3. "Add file" > "Upload files": drag in everything INSIDE the spellbook folder, including .github. Commit.
4. Open the "Actions" tab and wait for "Build mod".
   - If no workflow shows up, .github was not uploaded: "Add file" > "Create new file", name it
     .github/workflows/build.yml, paste that file's contents, commit.
5. Open the finished run, download "spellbook-mod", unzip it. Use the jar without "sources" in its name.
If the build fails with a red X, copy the error text and send it back to be fixed.

## Install
1. Install Fabric Loader for 1.21.1 from fabricmc.net/use.
2. Download Fabric API for 1.21.1 (modrinth.com/mod/fabric-api).
3. Put both the Fabric API jar and the spellbook jar in your .minecraft/mods folder.

## Play
- Place an iron block, put a redstone torch on all 4 sides, drop a book on top.
- Hold the spell book (either hand) and type a spell name in chat. Open the book to read all 100.
- kneel: holds every living thing within 50 blocks. Left click one while holding the book to free it.
- Only one book exists until it is destroyed. If it is lost another way (for example /clear),
  an operator can run /spellbookreset (needs cheats enabled).
