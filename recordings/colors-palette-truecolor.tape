# Screenshot of the truecolor color tier (used as an image in the article).
# Only the PNG matters; the .txt output is a throwaway by-product (git-ignored).
#
# The command is typed while hidden and wrapped in `{ clear; tput civis; ...; read -r _; }`:
# `clear` wipes the typed command line, `tput civis` hides the cursor, and `read` keeps
# the prompt from reappearing before the screenshot is taken.
# The height is tuned to the palette so the PNG has no empty space at the bottom.
Output recordings/colors-palette-truecolor.txt
Require pnpm

Set Shell "zsh"
Set FontSize 15
Set Width 1000
Set Height 458
Set Theme "Catppuccin Mocha"
Set Padding 20

Hide
Type "{ clear; tput civis; pnpm --dir typescript --silent colors:palette truecolor; read -r _; }"
Enter
Sleep 2s
Show
Sleep 500ms
Screenshot recordings/palette-truecolor.png
