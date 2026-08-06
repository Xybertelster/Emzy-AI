#!/usr/bin/env bash
set -e
# Build the Docker image and run it to produce advanced-apk.zip in ./out
IMAGE_NAME="emzy-builder"
OUTDIR="$(pwd)/out"
mkdir -p "$OUTDIR"

echo "Building Docker image $IMAGE_NAME..."
docker build -t "$IMAGE_NAME" .

echo "Running container to produce advanced-apk.zip (output -> $OUTDIR)..."
docker run --rm -v "$OUTDIR":/out "$IMAGE_NAME"

echo "Done. Check $OUTDIR/advanced-apk.zip"
