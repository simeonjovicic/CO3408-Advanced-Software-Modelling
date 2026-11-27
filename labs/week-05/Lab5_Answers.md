# Lab 5 – Starting a Greenfield Project with Git – Answers

Project repository: `hello-greenfield/` (own Git repository, published at https://github.com/simeonjovicic/hello-greenfield)

Final history on `main`:

```
53683e9 docs: add build and run instructions
876b033 feat: greet the name given on the command line
fb59198 feat: add hello world starter project
4db41ae chore: add .gitignore
```

## Q1

**After `git init`, which files and folders were untracked? Which one should never be committed, and why?**

`git status` listed `README.md`, `pom.xml`, `src/` and `target/` as untracked.
`target/` should never be committed. It is the build output that `mvn package` creates (compiled
`.class` files, test reports and the jar). It can be rebuilt from the source at any time, it changes
on every build and depends on the machine and JDK that built it. Committing it would bloat the
repository with binary files, make diffs noisy and cause pointless merge conflicts.

**What changed in `git status` once `.gitignore` existed?**

`target/` disappeared from the untracked list, because Git now ignores it. The new `.gitignore` file
itself appeared as untracked instead, so the list was `.gitignore`, `README.md`, `pom.xml`, `src/`.

**Why do we commit `.gitignore` before running `git add .`?**

`git add .` stages everything Git can see, so the ignore rules have to be in place first, otherwise
`target/` (and IDE files like `.idea/` or `*.iml`) would be staged and committed. `.gitignore` only
stops untracked files from being added; once a file is committed it stays tracked, and getting it
out again needs `git rm --cached` plus another commit. Committing `.gitignore` as the very first
commit also means the rules are part of the repository from the start, so everyone who clones it
gets the same rules, and the commit has one clear purpose (`chore: add .gitignore`).

## Q2

**Where was your change while you were on `main`? What happened to `App.java` when you switched back?**

The change only existed in the commit on `feature/greet-by-name`; `main` still pointed to the
older commit. When I switched to `main`, Git replaced the working copy of `App.java` with the
`main` version, so the file showed `greet("World")` again and `git log --oneline` showed only the
two first commits. When I switched back to `feature/greet-by-name`, Git restored the branch's
version of `App.java` and the `args`/`name` code was back. Nothing was lost; `git switch` simply
updates the working directory to match the branch being checked out.

**`git merge` reported Fast-forward. What does that mean, and why was no merge commit needed?**

No new commits had been made on `main` since the feature branch was created, so `main` was a
direct ancestor of `feature/greet-by-name`. The two histories had not diverged, so there was
nothing to combine: Git just moved the `main` pointer forward to the feature branch's latest
commit. A merge commit is only needed when both branches have new commits that have to be joined.
The history stays linear.

## Q3

**Why did we leave the GitHub repository empty?**

The repository already existed locally with its own history. If GitHub had added a README,
`.gitignore` or licence, the remote would start with a commit that is not in our local history.
The two histories would be unrelated, so `git push` would be rejected and we would have to pull
with `--allow-unrelated-histories` and merge (probably with conflicts in `README.md`/`.gitignore`).
With an empty remote, `git push -u origin main` simply uploads our four commits as they are.

**Name two decisions you made today that a team joining a brownfield project would simply have inherited.**

1. **The default branch name.** I chose `main` with `git init -b main`. In Lab 4 the
   Simple-Java-Calculator project already used `master`, and we just had to work with it.
2. **What is ignored (`.gitignore`).** I decided from the first commit that `target/`, `.idea/`,
   `*.iml` and the Eclipse files stay out of the repository. In Lab 4 the `.gitignore` already
   existed and we could only extend it (`chore: ignore out/, .idea/ and .env`).

Other decisions of the same kind: the commit message convention (`feat:`, `docs:`, `chore:`),
the branch naming scheme (`feature/…`, `docs/…`), the build tool and Java version (Maven,
release 17), and the repository name/host on GitHub.
