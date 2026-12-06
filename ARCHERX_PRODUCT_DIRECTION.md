# ArcherX Ide — Product Direction

ArcherX Ide is a phone-first Android development environment. Its identity is based on a unified visual-and-code workflow rather than reproducing a desktop IDE screen on a small display.

## Product principles

- Visual building stays direct: select a component, place it on the canvas, and edit its properties.
- Source editing stays professional: syntax-aware editing, search/replace, undo/redo, language support, and editor preferences.
- Project navigation is designed for touch: clear hierarchy, short paths, and actions close to the current context.
- Build feedback must be actionable: show the failing task, file, and location where available.
- The interface avoids decorative cards, gradients, glow effects, and oversized dashboard widgets.

## Current foundation

- Existing visual layout and block/logic editors remain the foundation for drag-and-drop development.
- Existing source editor uses the Sora-based editor component and supports language-aware configuration.
- Existing project list, project settings, build flow, resource tools, and extension support are retained.
- The home workspace has been refreshed with ArcherX-specific editorial hierarchy and a dedicated project section.

## Next engineering milestones

1. Unify navigation between Projects, Visual Studio, Logic Studio, and Source Studio.
2. Improve the visual editor property inspector and component search without changing its underlying project format.
3. Add source-editor file tabs, project-aware breadcrumbs, and clearer diagnostics where the current editor architecture permits.
4. Consolidate build output into a navigable Build Center.
5. Add project-wide search and a touch-friendly file explorer.
6. Validate import/export, extensions, generated projects, and APK builds on real Android devices.

Features in the milestones above are planned work, not claims that they are already implemented.
