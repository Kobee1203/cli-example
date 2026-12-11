Output recordings/colors-bad-vs-good.gif
Require pnpm

Set Shell "zsh"
Set FontSize 15
Set Width 1000
Set Height 600
Set Theme "Catppuccin Mocha"
Set Padding 20

Type "pnpm --dir typescript --silent colors:bad"
Enter
Sleep 1.5s

Type "echo ''"
Enter
Type "pnpm --dir typescript --silent colors:good"
Enter
Sleep 2s

Type "echo ''"
Enter
Type "NO_COLOR=1 pnpm --dir typescript --silent colors:good"
Enter
Sleep 2s
