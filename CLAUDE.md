# PcDisplayCapture: notes for agents

- No Android build here (`m`, `lunch`, soong, ninja). Static checks only.
- The owner asked for no tests in this project.
- Package, component, permission, AIDL descriptors, transaction order and the Bundle key are Magic Pointer's
  contract (README "Contract with Magic Pointer"): never rename them.
- Names start with an English verb or prefix. Commits: small, one topic, English, no AI attribution lines.
- Never put Google's APKs or code in this repository.
