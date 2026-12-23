#!/usr/bin/env bash

BROWSER=$1
ENVIRONMENT=$2
sbt scalafmtAll scalafmtCheckAll scalafmtSbtCheck clean compile -Dbrowser="${BROWSER:=chrome}" -Denvironment="${ENVIRONMENT:=local}" -Dbrowser.option.headless=false -DuseStub=false "testOnly uk.gov.hmrc.ui.specs.* -- -n uk.gov.hmrc.ui.tags.Local" testReport
