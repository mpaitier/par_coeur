package com.mpaitier.parcoeur.features.definition.data.datasources

import com.mpaitier.parcoeur.core.storage.ListStore
import com.mpaitier.parcoeur.features.chapter.data.datasources.ChapterLocalDataSource
import com.mpaitier.parcoeur.features.definition.data.models.DefinitionModel
import com.mpaitier.parcoeur.features.definition.data.models.ProgressModel
import com.mpaitier.parcoeur.features.image.data.models.ImageModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DefinitionLocalDataSource(private val store: ListStore<DefinitionModel>) : DefinitionDataSource {

    override fun observeAllDefinitions(): Flow<List<DefinitionModel>> = store.items

    override fun observeDefinitions(chapterId: String): Flow<List<DefinitionModel>> = store.items.map { list ->
        list.filter { it.chapterId == chapterId }
    }

    override fun observeDefinition(id: String): Flow<DefinitionModel?> = store.items.map { list ->
        list.firstOrNull { it.id == id }
    }

    override suspend fun insert(definition: DefinitionModel) {
        store.update { it + definition }
    }

    override suspend fun updateText(id: String, term: String, content: String, images: List<ImageModel>?) {
        store.update { list ->
            list.map {
                if (it.id == id) it.copy(term = term, content = content, images = images ?: it.images) else it
            }
        }
    }

    override suspend fun updateVisibility(id: String, isPublic: Boolean, visibility: String) {
        store.update { list ->
            list.map { if (it.id == id) it.copy(isPublic = isPublic, visibility = visibility) else it }
        }
    }

    override suspend fun updateLevel(id: String, level: String) {
        store.update { list -> list.map { if (it.id == id) it.copy(level = level) else it } }
    }

    override suspend fun recordExercise(id: String, level: String, practicedAt: Long) {
        store.update { list ->
            list.map { if (it.id == id) it.copy(level = level, practiceDates = it.practiceDates + practicedAt) else it }
        }
    }

    override suspend fun resetProgress(ids: Set<String>) {
        store.update { list ->
            list.map {
                if (it.id in ids) it.copy(level = ProgressModel.NOT_STARTED, practiceDates = emptyList()) else it
            }
        }
    }

    override suspend fun delete(id: String) {
        store.update { list -> list.filterNot { it.id == id } }
    }

    companion object {
        val SAMPLE_DEFINITIONS = listOf(
            DefinitionModel(
                id = "definition-mitochondria",
                chapterId = ChapterLocalDataSource.CELL_ID,
                term = "Mitochondrie",
                content = "Organite qui produit l’essentiel de l’énergie de la cellule, sous forme d’ATP, " +
                    "par la respiration cellulaire.",
                level = "LEVEL_4"
            ),
            DefinitionModel(
                id = "definition-ribosome",
                chapterId = ChapterLocalDataSource.CELL_ID,
                term = "Ribosome",
                content = "Complexe d’ARN et de protéines qui assure la synthèse des protéines " +
                    "à partir d’un ARN messager.",
                level = "LEVEL_2_MANY_BLANKS"
            ),
            DefinitionModel(
                id = "definition-nucleus",
                chapterId = ChapterLocalDataSource.CELL_ID,
                term = "Noyau",
                content = "Compartiment délimité par une double membrane, qui contient l’ADN " +
                    "de la cellule eucaryote.",
                level = "LEVEL_1_FEW_BLANKS"
            ),
            DefinitionModel(
                id = "definition-plasma-membrane",
                chapterId = ChapterLocalDataSource.CELL_ID,
                term = "Membrane plasmique",
                content = "Double couche de lipides associée à des protéines, qui délimite la cellule " +
                    "et contrôle les échanges avec le milieu extérieur.",
                level = "NOT_STARTED"
            ),
            DefinitionModel(
                id = "definition-mitosis",
                chapterId = ChapterLocalDataSource.CELL_DIVISION_ID,
                term = "Mitose",
                content = "Division d’une cellule en deux cellules filles génétiquement identiques " +
                    "à la cellule mère.",
                level = "NOT_STARTED"
            ),
            DefinitionModel(
                id = "definition-meiosis",
                chapterId = ChapterLocalDataSource.CELL_DIVISION_ID,
                term = "Méiose",
                content = "Succession de deux divisions qui produit quatre cellules haploïdes, " +
                    "à l’origine des gamètes.",
                level = "NOT_STARTED"
            ),
            DefinitionModel(
                id = "definition-legal-personality",
                chapterId = ChapterLocalDataSource.PERSONS_ID,
                term = "Personnalité juridique",
                content = "Aptitude à être titulaire de droits et d’obligations.",
                level = "LEVEL_3_FEW_BLANKS"
            ),
            DefinitionModel(
                id = "definition-legal-capacity",
                chapterId = ChapterLocalDataSource.PERSONS_ID,
                term = "Capacité juridique",
                content = "Aptitude à acquérir des droits et à les exercer soi-même.",
                level = "NOT_STARTED"
            ),
            DefinitionModel(
                id = "definition-contract",
                chapterId = ChapterLocalDataSource.OBLIGATIONS_ID,
                term = "Contrat",
                content = "Accord de volontés entre deux ou plusieurs personnes destiné à créer, modifier, " +
                    "transmettre ou éteindre des obligations (article 1101 du Code civil).",
                level = "LEVEL_1_MANY_BLANKS"
            ),
            DefinitionModel(
                id = "definition-extinctive-prescription",
                chapterId = ChapterLocalDataSource.OBLIGATIONS_ID,
                term = "Prescription extinctive",
                content = "Mode d’extinction d’un droit résultant de l’inaction de son titulaire pendant " +
                    "un certain laps de temps (article 2219 du Code civil).",
                level = "NOT_STARTED"
            )
        )
    }
}
