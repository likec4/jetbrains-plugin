package likec4.plugin.skills

import com.intellij.mcpserver.skills.AgentSkillTarget
import com.intellij.mcpserver.skills.BundledSkill
import com.intellij.mcpserver.skills.BundledSkillsProvider

/**
 * Ships the LikeC4 DSL Agent Skill with the plugin.
 *
 * Loaded only when the IDE has the `intellij.mcpserver.skills` module (2026.3+).
 */
class LikeC4BundledSkillsProvider : BundledSkillsProvider {
  override fun registeredSkills(): List<BundledSkill> = listOf(
    BundledSkill(
      skillId = SKILL_ID,
      targets = AgentSkillTarget.ALL,
      resourcePath = "${BundledSkill.DEFAULT_RESOURCE_ROOT}/$SKILL_ID",
    ),
  )

  companion object {
    const val SKILL_ID = "likec4-dsl"
  }
}
