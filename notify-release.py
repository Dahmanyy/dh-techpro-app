# Sends the "new version" push. Usage: python notify-release.py customer|technician
# Needs: pip install google-auth requests, and FIREBASE_SERVICE_ACCOUNT (the key JSON).
import json, os, sys
from google.oauth2 import service_account
from google.auth.transport.requests import AuthorizedSession

info = json.loads(os.environ["FIREBASE_SERVICE_ACCOUNT"])
creds = service_account.Credentials.from_service_account_info(
    info, scopes=["https://www.googleapis.com/auth/firebase.messaging"])
name = {"customer": "DH TechPro", "technician": "DH Technicians"}[sys.argv[1]]
r = AuthorizedSession(creds).post(
    f"https://fcm.googleapis.com/v1/projects/{info['project_id']}/messages:send",
    json={"message": {
        "topic": f"updates_{sys.argv[1]}",
        "notification": {"title": f"{name} update available", "body": "Tap to install the new version."},
        "data": {"open": "update"},
    }})
r.raise_for_status()
print("Sent")
