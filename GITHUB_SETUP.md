# GitHub Setup - Stap voor Stap

## Je Git repository is klaar! ✅

Nu moet je:

## Stap 1: Maak een GitHub Account (als je die nog niet hebt)

Ga naar https://github.com en maak een gratis account.

## Stap 2: Maak een Nieuwe Repository op GitHub

### Via GitHub Website (Makkelijkst):

1. **Open GitHub in je browser**
   - Ga naar https://github.com/new

2. **Repository Details:**
   - Repository name: `WarpTerminalAndroid` (of wat je wilt)
   - Description: `Warp Terminal for Android - Terminal Emulator App`
   - Visibility: **Public** (of Private als je wilt)
   - **NIET** aanvinken: "Initialize with README" (we hebben al een README)
   - Klik op **"Create repository"**

3. **Je krijgt een pagina met instructies**
   - Kopieer de repository URL (eindigt op `.git`)
   - Bijvoorbeeld: `https://github.com/jouw-username/WarpTerminalAndroid.git`

## Stap 3: Push je Code naar GitHub

### Via Termux:

```bash
# Ga naar je project
cd ~/downloads/WarpAndroid

# Add GitHub als remote (vervang met JOUW URL!)
git remote add origin https://github.com/JOUW-USERNAME/WarpTerminalAndroid.git

# Push naar GitHub
git push -u origin main
```

**Als je een wachtwoord nodig hebt:**
- GitHub gebruikt nu **Personal Access Tokens** in plaats van wachtwoorden
- Ga naar: https://github.com/settings/tokens
- Klik "Generate new token (classic)"
- Geef het de naam "Termux" en selecteer "repo" scope
- Kopieer de token (begint met `ghp_...`)
- Gebruik dit als wachtwoord bij git push

**Alternatief: SSH Key Setup** (veiliger):

```bash
# Genereer SSH key (als je die nog niet hebt)
ssh-keygen -t ed25519 -C "jouw-email@example.com"

# Kopieer public key
cat ~/.ssh/id_ed25519.pub

# Ga naar GitHub → Settings → SSH and GPG keys → New SSH key
# Plak je public key daar

# Wijzig remote naar SSH
git remote set-url origin git@github.com:JOUW-USERNAME/WarpTerminalAndroid.git

# Push
git push -u origin main
```

## Stap 4: GitHub Actions wordt Automatisch Geactiveerd!

Zodra je pushed:

1. **GitHub Actions start automatisch** 🚀
2. Het build proces duurt ~5-10 minuten
3. Je kunt de voortgang volgen op:
   - https://github.com/JOUW-USERNAME/WarpTerminalAndroid/actions

## Stap 5: Download je APK

### Via GitHub Website:

1. Ga naar je repository
2. Klik op **"Actions"** tab bovenaan
3. Klik op de meest recente workflow run
4. Scroll naar beneden naar **"Artifacts"** sectie
5. Download **"warp-terminal-debug"**
6. Unzip het bestand op je Android device
7. Installeer de APK!

### Via Termux (met GitHub CLI):

```bash
# Install GitHub CLI
pkg install gh

# Login
gh auth login

# Download latest artifact
gh run download -n warp-terminal-debug

# De APK staat nu in je huidige directory
ls -lh app-debug.apk
```

## Elke Keer dat je Code Update:

```bash
# Maak wijzigingen in je code
# ...

# Commit je wijzigingen
git add .
git commit -m "Beschrijving van wat je hebt veranderd"

# Push naar GitHub
git push

# GitHub Actions build automatisch een nieuwe APK! 🎉
```

## Troubleshooting

### "Permission denied (publickey)"
- Je SSH key is niet goed geconfigureerd
- Gebruik HTTPS in plaats van SSH
- Of setup SSH key opnieuw

### "Authentication failed"
- Gebruik een Personal Access Token in plaats van wachtwoord
- Genereer op: https://github.com/settings/tokens

### "Build failed" in GitHub Actions
- Klik op de failed workflow in Actions tab
- Bekijk de logs om te zien wat er mis ging
- Meestal een Gradle of dependency issue

### Kan APK niet downloaden
- Zorg dat de workflow run compleet is (groene vinkje)
- Artifacts zijn 90 dagen beschikbaar
- Download via browser of GitHub CLI

## Status Check

Jouw setup is succesvol als:

✅ Git repository is initialized
✅ Code is gecommit (29 files, 1809 lines)
✅ GitHub Actions workflow is configured
✅ Je hebt een GitHub account
⏳ Je moet nog: Repository maken en code pushen

## Volgende Stap

1. **Maak nu je GitHub repository** (zie Stap 2 hierboven)
2. **Push je code** (zie Stap 3)
3. **Wacht 5-10 minuten** voor de build
4. **Download en installeer je APK!** 🎉

---

**Hulp nodig?**
- GitHub Docs: https://docs.github.com/
- GitHub Actions: https://docs.github.com/en/actions

Veel succes! 🚀
