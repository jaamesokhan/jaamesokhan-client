# Project skills

Codex discovers these skills in `.agents/skills`. Claude Code uses the same
directory through the relative symlink at `.claude/skills`. Start a new session
from the repository root after checkout. Try `$using-superpowers` in Codex or
`/using-superpowers` in Claude Code. For UI work, use `$frontend-design` or
`/frontend-design`, respectively.

This project includes the skill files and their helpers. It does not install
global plugins or automatic session hooks.

| Source | Installed files | License |
| --- | --- | --- |
| [Superpowers v7.1.0](https://github.com/obra/superpowers/tree/522986dabe61efd8bee711a6ffe30df679cf6195/skills) | All 15 skill directories from upstream | [MIT](SUPERPOWERS-LICENSE) |
| [Anthropic Skills](https://github.com/anthropics/skills/tree/c82f95bc9d46711013adb11f692bcd915f559ce0/skills/frontend-design) | `frontend-design/` | [Apache 2.0](frontend-design/LICENSE.txt) |

When updating, copy the complete skill directories, including scripts and
references, and update the pinned links and licenses above.
