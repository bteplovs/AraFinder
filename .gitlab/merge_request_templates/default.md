<!--- Write a description of what the merge request does here --->
<!--- These comments won't appear in the final MR, so you can just leave them here -->



<!--- Leave the below review checklist in for the reviewer(s) --->
<details>
<summary>Review Checklist</summary>
To be completed by the reviewer(s). <br>
Full Version:
[COURSE/admin/Code Review Process](https://docs.google.com/document/d/1ljg3YNIZ4f_9pJevfEV7SVZVCZJOc1jB3gJiP_Rh064/edit?tab=t.0)

<!-- To mark a task as done simply replace [ ] with [x] -->
<!-- If there are multiple reviewers each add your own checkbox column, like [ ] [ ] -->

1. [ ] Naming
    - Names make sense and match Java naming conventions.
2. [ ] Javadoc
    - Javadocs document enough but not too much (no getters), are properly formatted and properly explain what they are meant to.
3. [ ] Acceptance tests pass
    - If the MR touches things that the user can interact with, do the acceptance tests related to that pass?
4. [ ] Few code smells
    - Check that things such as duplicate code or long methods can be explained.
5. [ ] Unit tests
    - Do unit tests cover the added code properly and properly test edge cases?
6. [ ] UI team has to review UI
    - If a MR touches UI design then someone from the UI team must review it by pulling and doing a visual check.
</details>