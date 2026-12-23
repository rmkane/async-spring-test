# Prints help for a Makefile from its "## " comments, following `include`
# lines in place so included targets appear under the section that includes
# them. Include paths must be literal (no make variables).
#
# Usage: awk -v file=Makefile -v color=1 -f help.awk

function show(path,    line, name, value, desc) {
    while ((getline line < path) > 0) {
        if (line ~ /^include /) {
            name = line
            sub(/^include +/, "", name)
            sub(/ +$/, "", name)
            show(name)
        } else if (line ~ /^##@ /) {
            printf "\n%s%s%s\n", bold, substr(line, 5), reset
        } else if (line ~ /^[A-Za-z0-9_-]+:.*## /) {
            name = line; sub(/:.*/, "", name)
            desc = line; sub(/^.*## /, "", desc)
            printf "  %s%-20s%s %s\n", cyan, name, reset, desc
        } else if (line ~ /^[A-Z_]+ *\?=.*## /) {
            name = line; sub(/ *\?=.*/, "", name)
            value = line; sub(/^[^=]*= */, "", value); sub(/ *## .*/, "", value)
            desc = line; sub(/^.*## /, "", desc)
            printf "  %s%-20s%s %s (default: %s)\n", yellow, name, reset, desc, value
        }
    }
    close(path)
}

BEGIN {
    if (color) {
        bold = "\033[1m"; cyan = "\033[36m"; yellow = "\033[33m"; reset = "\033[0m"
    }
    printf "Usage: make %s<target>%s [VAR=value]\n", cyan, reset
    show(file)
    exit
}
