#!/usr/bin/env bash
# Issue-Driven Step-Wise Evaluator for Spring Boot AI Bootcamp (TaskFlow API — Java 25 LTS)

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/../.." && pwd)"
STEP_FILE="$REPO_ROOT/.github/current_step.txt"
STEPS_DIR="$REPO_ROOT/.github/steps"
README_FILE="$REPO_ROOT/README.md"

cd "$REPO_ROOT"

git config user.name "github-actions[bot]"
git config user.email "github-actions[bot]@users.noreply.github.com"

CURRENT_STEP="0"
if [ -f "$STEP_FILE" ]; then
  CURRENT_STEP=$(cat "$STEP_FILE" | tr -d '[:space:]')
fi

BRANCH="${REF_NAME:-$(git rev-parse --abbrev-ref HEAD)}"

echo "============================================================"
echo "🤖 TaskFlow Evaluator — Spring Boot + Java 25 + AI Lab"
echo "   Step: $CURRENT_STEP | Branch: $BRANCH"
echo "============================================================"

find_open_issue() {
  local query="$1"
  gh issue list --state open --search "$query in:title" --json number -q '.[0].number' 2>/dev/null || echo ""
}

ensure_issue_created() {
  local title="$1"
  local body_file="$2"
  local existing
  existing=$(gh issue list --state all --search "$title in:title" --json number -q '.[0].number' 2>/dev/null || echo "")
  if [ -z "$existing" ]; then
    gh issue create --title "$title" --body-file "$body_file"
  fi
}

advance_on_main() {
  local next_step="$1"
  local next_readme="$2"
  local commit_msg="$3"

  echo "$next_step" > "$STEP_FILE"
  cp "$next_readme" "$README_FILE"
  git add "$README_FILE" "$STEP_FILE"
  git commit -m "$commit_msg [skip ci]"
  git push origin main
}

run_step_check() {
  local step_num="$1"
  local next_step="$2"
  local test_selector="$3"
  local current_tag="$4"
  local next_title="$5"
  local next_issue_file="$6"
  local next_readme="$7"
  local fail_hint="$8"

  local issue_num
  issue_num=$(find_open_issue "$current_tag")

  if mvn -B test -Dtest="$test_selector" --no-transfer-progress; then
    if [ "$BRANCH" = "main" ]; then
      if [ -n "$issue_num" ]; then
        if [ "$next_step" = "completed" ]; then
          gh issue comment "$issue_num" --body "🏆 **All 6 steps passed on \`main\`!** Closing Issue #$issue_num. Congratulations on completing the Spring Boot AI Bootcamp!"
        else
          gh issue comment "$issue_num" --body "🎉 **Task $step_num passed on \`main\`!** Closing Issue #$issue_num and opening **Task $next_step**. Run \`git pull origin main\` to sync your progress bar."
        fi
        gh issue close "$issue_num"
      fi

      if [ "$next_step" != "completed" ]; then
        ensure_issue_created "$next_title" "$next_issue_file"
        advance_on_main "$next_step" "$next_readme" "🤖 [Step-Wise Lab] Complete Task $step_num and open Task $next_step"
      else
        advance_on_main "completed" "$next_readme" "🤖 [Step-Wise Lab] Complete all 6 Spring Boot Tasks!"
      fi
    elif [ -n "$issue_num" ]; then
      gh issue comment "$issue_num" --body "✅ **Task $step_num tests passed on \`$BRANCH\`!** Merge into \`main\` via Pull Request to close this Issue and unlock the next step."
    fi
  else
    [ -n "$issue_num" ] && gh issue comment "$issue_num" --body "❌ **Task $step_num tests failed on \`$BRANCH\`.** $fail_hint"
    exit 1
  fi
}

case "$CURRENT_STEP" in
  0)
    git checkout main || true
    ensure_issue_created "[Task 1] First REST API & IoC Basics" "$STEPS_DIR/issue-1.md"
    advance_on_main "1" "$STEPS_DIR/step-1.md" "🤖 [Step-Wise Lab] Open Task 1"
    ;;
  1)
    run_step_check "1" "2" \
      "Step1HealthApiTest" \
      "[Task 1]" \
      "[Task 2] Layered CRUD, Java Records & Validation" \
      "$STEPS_DIR/issue-2.md" \
      "$STEPS_DIR/step-2.md" \
      "Check \`HealthController.java\` — \`GET /api/health\` must return \`status: UP\`, \`service: taskflow\`, and \`javaVersion\`."
    ;;
  2)
    run_step_check "2" "3" \
      "Step1HealthApiTest,Step2TaskCrudTest" \
      "[Task 2]" \
      "[Task 3] Persistence with Spring Data JPA & H2" \
      "$STEPS_DIR/issue-3.md" \
      "$STEPS_DIR/step-3.md" \
      "Check \`TaskController.java\`, \`TaskService.java\`, and \`GlobalExceptionHandler.java\` for CRUD, 400 validation, and 404 responses."
    ;;
  3)
    run_step_check "3" "4" \
      "Step1HealthApiTest,Step2TaskCrudTest,Step3JpaRelationTest" \
      "[Task 3]" \
      "[Task 4] Interactive OpenAPI Docs & Actuator" \
      "$STEPS_DIR/issue-4.md" \
      "$STEPS_DIR/step-4.md" \
      "Check \`ProjectController.java\`, \`TaskService.createTask()\`, \`getTasksByProject()\`, and status filtering in \`getAllTasks()\`."
    ;;
  4)
    run_step_check "4" "5" \
      "Step1HealthApiTest,Step2TaskCrudTest,Step3JpaRelationTest,Step4DocsAndServiceTest" \
      "[Task 4]" \
      "[Task 5] Authentication & Authorization (Spring Security 6)" \
      "$STEPS_DIR/issue-5.md" \
      "$STEPS_DIR/step-5.md" \
      "Verify \`/v3/api-docs\` and \`/actuator/health\` return 200 OK and check your service unit tests."
    ;;
  5)
    run_step_check "5" "6" \
      "Step1HealthApiTest,Step2TaskCrudTest,Step3JpaRelationTest,Step4DocsAndServiceTest,Step5SecurityTest" \
      "[Task 5]" \
      "[Task 6] Concurrency & Race Condition Fix (@Version)" \
      "$STEPS_DIR/issue-6.md" \
      "$STEPS_DIR/step-6.md" \
      "Check \`SecurityConfig.java\`: enable \`@EnableMethodSecurity\`, HTTP Basic, BCrypt users (\`alice\`, \`bob\`, \`admin\`), public \`/api/health\`, and \`401\`/\`403\` enforcement."
    ;;
  6)
    run_step_check "6" "completed" \
      "Step1HealthApiTest,Step2TaskCrudTest,Step3JpaRelationTest,Step4DocsAndServiceTest,Step5SecurityTest,Step6RaceConditionTest" \
      "[Task 6]" \
      "" \
      "" \
      "$STEPS_DIR/completed.md" \
      "Check \`TaskService.claimTask()\`, \`TaskController.claimTask()\`, and make sure you added \`@Version\` to \`Task.java\` so only 1 concurrent thread wins!"
    ;;
  *)
    mvn -B test --no-transfer-progress
    ;;
esac
