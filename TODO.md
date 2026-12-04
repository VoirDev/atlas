# TODO

- `LocalizedName` folds every name and translation for search while a dataset loads. Russia's 5,398
  cities carry 86,368 translations, and loading them with every locale takes about 2.3 s on
  Node.js and 2.9 s on the iOS simulator in debug builds, against 0.24 s on the JVM. Folding on
  first search, in `atlas-core` `LocalizedName`, would move that cost off startup.
