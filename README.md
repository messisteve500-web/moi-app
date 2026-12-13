# Moi — projet Cordova

Ce dossier contient une app Cordova prête à être compilée en APK Android, à partir de l'interface web `www/index.html` (ton app "Moi").

La compilation se fait **via GitHub Actions**, pas directement dans Termux (compiler un APK dans Termux demande tout le SDK Android, ce qui est très lourd). Termux ne sert ici qu'à envoyer le code sur GitHub.

## 1. Dans Termux

```bash
pkg update && pkg upgrade
pkg install git

cd ~
unzip moi-app.zip
cd moi-app

git init
git add .
git commit -m "Première version de Moi"
```

## 2. Créer le dépôt GitHub

Sur github.com, crée un nouveau dépôt vide nommé par exemple `moi-app` (sans README ni .gitignore).

Puis dans Termux :

```bash
git branch -M main
git remote add origin https://github.com/TON_UTILISATEUR/moi-app.git
git push -u origin main
```

Il te sera demandé ton nom d'utilisateur GitHub et un **token d'accès personnel** (pas ton mot de passe) : crée-le dans GitHub → Settings → Developer settings → Personal access tokens.

## 3. Compilation automatique

Dès que le code est poussé, l'onglet **Actions** de ton dépôt GitHub lance automatiquement la compilation (fichier `.github/workflows/build.yml`).

Une fois le workflow terminé (quelques minutes) :
- Ouvre l'onglet **Actions** → le run terminé → section **Artifacts**
- Télécharge `moi-debug-apk` : c'est ton APK, prêt à installer sur un téléphone Android (active "Sources inconnues" si besoin).

## 4. Modifier l'app

Pour changer l'interface, édite `www/index.html`, puis :

```bash
git add .
git commit -m "Mise à jour"
git push
```

La compilation repart automatiquement.

## Icône

Une icône par défaut (`res/icon.png`) est fournie. Remplace-la par la tienne (512×512 px) pour personnaliser l'app.
.
