# -*- coding: utf-8 -*-
"""Buduje plik Zwrotnice.apk z aktualnego index.html (bez kopiowania recznego).

Uzycie:  python android/build.py
Wymaga: Android SDK + JDK 17+ (skrypt sam znajdzie JDK z Gradle/Android Studio).
"""
import glob
import os
import shutil
import subprocess
import sys

ANDROID = os.path.dirname(os.path.abspath(__file__))
REPO = os.path.dirname(ANDROID)


def znajdz_java():
    kandydaci = []
    jh = os.environ.get('JAVA_HOME')
    if jh:
        kandydaci.append(os.path.join(jh, 'bin', 'java.exe'))
    kandydaci += sorted(glob.glob(os.path.expanduser('~/.gradle/jdks/*/bin/java.exe')), reverse=True)
    for studio in (r'C:\Programy\Android Studio', r'C:\Program Files\Android\Android Studio'):
        kandydaci.append(os.path.join(studio, 'jbr', 'bin', 'java.exe'))
    for k in kandydaci:
        if os.path.isfile(k):
            return os.path.dirname(os.path.dirname(k))
    return None


def znajdz_sdk():
    for z in (os.environ.get('ANDROID_HOME'), os.environ.get('ANDROID_SDK_ROOT'),
              os.path.expandvars(r'%LOCALAPPDATA%\Android\Sdk')):
        if z and os.path.isdir(z):
            return z
    return None


def main():
    java = znajdz_java()
    if not java:
        print('Nie znaleziono JDK 17+ (ustaw JAVA_HOME).')
        return 1
    sdk = znajdz_sdk()
    if not sdk:
        print('Nie znaleziono Android SDK (ustaw ANDROID_HOME).')
        return 1
    lp = os.path.join(ANDROID, 'local.properties')
    if not os.path.isfile(lp):
        with open(lp, 'w', encoding='utf-8') as f:
            f.write('sdk.dir=' + sdk.replace('\\', '\\\\').replace(':', '\\:') + '\n')
    env = dict(os.environ)
    env['JAVA_HOME'] = java
    env['ANDROID_HOME'] = sdk
    env['ANDROID_SDK_ROOT'] = sdk
    gradlew = os.path.join(ANDROID, 'gradlew.bat')
    cmd = [gradlew, 'assembleDebug'] + sys.argv[1:]
    print('JAVA_HOME =', java)
    print('SDK       =', sdk)
    r = subprocess.run(cmd, cwd=ANDROID, env=env)
    if r.returncode != 0:
        return r.returncode
    apk = os.path.join(ANDROID, 'app', 'build', 'outputs', 'apk', 'debug', 'Zwrotnice-debug.apk')
    if not os.path.isfile(apk):
        apki = glob.glob(os.path.join(ANDROID, 'app', 'build', 'outputs', 'apk', 'debug', '*.apk'))
        if not apki:
            print('Nie znaleziono zbudowanego APK.')
            return 1
        apk = apki[0]
    out = os.path.join(REPO, 'Zwrotnice.apk')
    shutil.copyfile(apk, out)
    print('Gotowe:', out, '(%.2f MB)' % (os.path.getsize(out) / 1048576.0))
    return 0


if __name__ == '__main__':
    sys.exit(main())
