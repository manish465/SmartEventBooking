#!/bin/bash
sleep 5
awslocal s3 mb s3://event-images
awslocal s3 ls
echo "S3 buckets created successfully"