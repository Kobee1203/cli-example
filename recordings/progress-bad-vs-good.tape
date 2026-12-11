Output recordings/progress-bad-vs-good.gif
Require pnpm

Set Shell "zsh"
Set FontSize 15
Set Width 1050
Set Height 520
Set Theme "Catppuccin Mocha"
Set Padding 20

Type "pnpm --dir typescript --silent progress:bad"
Enter
Sleep 2.5s

Type "echo ''"
Enter
Type "pnpm --dir typescript --silent progress:good"
Enter
Sleep 3.5s

Type "echo ''"
Enter
Type "pnpm --dir typescript --silent progress:lib"
Enter
Sleep 4s
