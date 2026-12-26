/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.tools.properties.utils;

import lombok.Getter;

/**
 * Version of the code, written in {@code git.properties} when the project is compiled.
 *
 * <p>The names of the fields are the keys of the file, with underscores in place of the dots.
 */
@Getter
public class PropertiesGit {
    /** Value of the file, or null if the project was compiled without Git. */
    private String git_branch, git_build_host, git_build_time, git_build_version, git_commit_id, git_commit_id_abbrev, git_commit_time,
            git_dirty, git_local_branch_ahead, git_local_branch_behind, git_remote_origin_url, git_tags, git_total_commit_count;

    /** Create an empty version. */
    public PropertiesGit() {}
}
