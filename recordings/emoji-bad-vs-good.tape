Output recordings/emoji-bad-vs-good.gif
Require pnpm

Set Shell "zsh"
Set FontSize 15
Set Width 1050
Set Height 580
Set Theme "Catppuccin Mocha"
Set Padding 20

Type "pnpm --dir typescript --silent emoji:bad"
Enter
Sleep 2s

Type "echo ''"
Enter
Type "pnpm --dir typescript --silent emoji:good"
Enter
Sleep 3s
