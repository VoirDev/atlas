# Helpers shared by the release scripts. Source it; it reads no environment of its own.

# Prints a message to standard error and exits with failure.
fail() {
  echo "$*" >&2
  exit 1
}

# Prints the release version from VERSION, failing unless it is MAJOR.MINOR.PATCH.
read_version() {
  local version
  version="$(tr -d '[:space:]' < VERSION)"
  [[ "$version" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]] || fail "VERSION holds '$version', not MAJOR.MINOR.PATCH."
  echo "$version"
}

# Prints the artifactIds in ci/release/packages, without comments or blank lines.
read_packages() {
  grep -vE '^[[:space:]]*(#|$)' ci/release/packages
}

# Prints the CHANGELOG.md section of a version, without its heading.
changelog_section() {
  awk -v heading="## [$1]" '
    index($0, heading) == 1 { found = 1; next }
    found && /^## \[/ { exit }
    found { print }
  ' CHANGELOG.md
}
