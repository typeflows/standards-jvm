# Workflows

```mermaid
flowchart LR
    push(["📤 push"])
    publishtogithubpackagesyml["Publish to GitHub Packages"]
    push -->|"tags(only: 1)"|publishtogithubpackagesyml
```

## Workflows

- [Publish to GitHub Packages - Publish to GitHub Packages](./publish-to-github-packages/)