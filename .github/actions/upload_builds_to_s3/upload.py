import boto3
import os
import sys
from pathlib import Path

bucket = os.environ["INPUT_BUCKET"]
folder = Path(os.environ["INPUT_FOLDER"])
region = os.environ.get("INPUT_REGION") or None

if not folder.is_dir():
    sys.exit(f"Folder '{folder}' not found")

# Credentials are read from AWS_ACCESS_KEY_ID / AWS_SECRET_ACCESS_KEY
s3 = boto3.client("s3", region_name=region)

for path in folder.rglob("*"):
    if path.is_file():
        key = path.relative_to(folder).as_posix()
        print(f"Uploading {path} -> s3://{bucket}/{key}")
        s3.upload_file(str(path), bucket, key)
